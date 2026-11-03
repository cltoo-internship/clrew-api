package com.mooncademy.application.module.challenge.bo

import com.mooncademy.application.module.challenge.dto.CertificationReactionCount
import com.mooncademy.application.module.challenge.dto.CertificationReactionResponse
import com.mooncademy.application.module.challenge.repository.CertificationReactionRepository
import org.springframework.stereotype.Component

@Component
class CertificationReactionBo(
    private val certificationReactionRepository: CertificationReactionRepository,
) {
    /** 인증별 응원 현황. 많이 받은 이모지부터 정렬하며, 응원이 없는 인증은 결과에 없다. */
    fun findReactionsByCertificationId(
        certificationIds: List<Long>,
        memberId: Long,
    ): Map<Long, List<CertificationReactionResponse>> {
        if (certificationIds.isEmpty()) {
            return emptyMap()
        }

        val myReactions = certificationReactionRepository.findMyReactions(memberId, certificationIds)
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
}
