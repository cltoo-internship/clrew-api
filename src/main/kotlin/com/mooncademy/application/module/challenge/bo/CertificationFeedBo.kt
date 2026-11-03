package com.mooncademy.application.module.challenge.bo

import com.mooncademy.application.module.challenge.dto.CertificationCardDesign
import com.mooncademy.application.module.challenge.dto.CertificationFeedResponse
import com.mooncademy.application.module.challenge.repository.CertificationRepository
import com.mooncademy.application.module.media.bo.MediaBo
import com.mooncademy.application.module.member.bo.MemberBo
import com.mooncademy.application.module.race.dto.RaceChallengeInfo
import com.mooncademy.application.util.DistanceUtils
import org.springframework.stereotype.Component

@Component
class CertificationFeedBo(
    private val certificationRepository: CertificationRepository,
    private val certificationReactionBo: CertificationReactionBo,
    private val memberBo: MemberBo,
    private val mediaBo: MediaBo,
) {
    /** certificationIds 순서대로 피드 카드를 만든다. raceByCertificationId 는 카드에 표시할 대회다. */
    fun findCertificationFeeds(
        certificationIds: List<Long>,
        raceByCertificationId: Map<Long, RaceChallengeInfo>,
        memberId: Long?,
    ): List<CertificationFeedResponse> {
        if (certificationIds.isEmpty()) {
            return emptyList()
        }

        val certificationById = certificationRepository.findCertifications(certificationIds).associateBy { it.id!! }
        val imageUrlByMediaId = mediaBo.findAccessUrlByMediaId(certificationById.values.mapNotNull { it.mediaId })
        val reactionsByCertificationId =
            certificationReactionBo.findReactionsByCertificationId(certificationIds, memberId)
        val reactorsByCertificationId = certificationReactionBo.findReactorsByCertificationId(certificationIds)
        val memberNameById = memberBo.findMemberNames(
            certificationById.values.map { it.memberId } +
                reactorsByCertificationId.values.map { it.firstReactorMemberId },
        )

        return certificationIds.map { certificationId ->
            val certification = certificationById.getValue(certificationId)
            val race = raceByCertificationId.getValue(certificationId)
            val reactors = reactorsByCertificationId[certificationId]

            CertificationFeedResponse(
                id = certificationId,
                raceId = race.id,
                raceShortName = race.shortName ?: race.name,
                memberId = certification.memberId,
                memberName = memberNameById[certification.memberId],
                imageUrl = certification.mediaId?.let { imageUrlByMediaId[it] },
                card = CertificationCardDesign.of(certification),
                runDate = certification.runDate,
                distanceKm = DistanceUtils.toDistanceKm(certification.distanceM),
                durationSeconds = certification.durationSec,
                reactions = reactionsByCertificationId[certificationId].orEmpty(),
                firstReactorName = reactors?.let { memberNameById[it.firstReactorMemberId] },
                reactorCount = reactors?.reactorCount ?: 0,
                mine = certification.memberId == memberId,
                createdAt = certification.createdAt,
            )
        }
    }
}
