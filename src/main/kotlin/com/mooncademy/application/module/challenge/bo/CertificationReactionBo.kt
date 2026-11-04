package com.mooncademy.application.module.challenge.bo

import com.mooncademy.application.module.challenge.dto.CertificationReactionCount
import com.mooncademy.application.module.challenge.dto.CertificationReactionResponse
import com.mooncademy.application.module.challenge.dto.CertificationReactors
import com.mooncademy.application.module.challenge.repository.CertificationReactionRepository
import org.springframework.stereotype.Component

@Component
class CertificationReactionBo(
    private val certificationReactionRepository: CertificationReactionRepository,
) {
    /** 인증별 응원 현황. 많이 받은 이모지부터 정렬하며, 응원이 없는 인증은 결과에 없다. memberId 가 null 이면 비회원이다. */
    fun findReactionsByCertificationId(
        certificationIds: List<Long>,
        memberId: Long?,
    ): Map<Long, List<CertificationReactionResponse>> {
        if (certificationIds.isEmpty()) {
            return emptyMap()
        }

        val myReactions = memberId
            ?.let { certificationReactionRepository.findMyReactions(it, certificationIds) }
            .orEmpty()
            .map { it.certificationId to it.emoji }
            .toSet()

        return certificationReactionRepository.findReactionCounts(certificationIds)
            .sortedWith(compareByDescending<CertificationReactionCount> { it.count }.thenBy { it.emoji })
            .groupBy(
                keySelector = { it.certificationId },
                valueTransform = {
                    CertificationReactionResponse(
                        emoji = it.emoji,
                        count = it.count,
                        reactedByMe = (it.certificationId to it.emoji) in myReactions,
                    )
                },
            )
    }

    /** 인증별 응원 회원 수와 최초 응원자. 최초 응원을 취소하면 그다음 응원자가 최초가 된다. */
    fun findReactorsByCertificationId(certificationIds: List<Long>): Map<Long, CertificationReactors> {
        if (certificationIds.isEmpty()) {
            return emptyMap()
        }

        val summaries = certificationReactionRepository.findReactorSummaries(certificationIds)
        val firstReactionById = certificationReactionRepository
            .findReactions(summaries.map { it.firstReactionId })
            .associateBy { it.id!! }

        return summaries.associate {
            it.certificationId to CertificationReactors(
                firstReactorMemberId = firstReactionById.getValue(it.firstReactionId).memberId,
                reactorCount = it.reactorCount,
            )
        }
    }
}
