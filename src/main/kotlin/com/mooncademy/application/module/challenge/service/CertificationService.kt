package com.mooncademy.application.module.challenge.service

import com.mooncademy.application.module.challenge.dto.CertificationCardDesign
import com.mooncademy.application.module.challenge.dto.CertifiedRaceResponse
import com.mooncademy.application.module.challenge.dto.CreateCertificationResponse
import com.mooncademy.application.module.challenge.entity.Certification
import com.mooncademy.application.module.challenge.entity.CertificationRace
import com.mooncademy.application.module.challenge.enums.ChallengeMission
import com.mooncademy.application.module.challenge.repository.CertificationRaceRepository
import com.mooncademy.application.module.challenge.repository.CertificationRepository
import com.mooncademy.application.module.challenge.validator.CertificationValidator
import com.mooncademy.application.module.media.bo.MediaBo
import com.mooncademy.application.module.race.bo.RaceBo
import com.mooncademy.application.util.DateTimeUtils
import com.mooncademy.application.util.DistanceUtils
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import java.time.LocalDate

@Service
class CertificationService(
    private val certificationRepository: CertificationRepository,
    private val certificationRaceRepository: CertificationRaceRepository,
    private val certificationValidator: CertificationValidator,
    private val raceBo: RaceBo,
    private val mediaBo: MediaBo,
) {
    /** 인증 1건을 저장하고, 함께 고른 대회마다 이번 주 인증 횟수를 1씩 올린다. */
    @Transactional
    fun createCertification(
        memberId: Long,
        raceIds: List<Long>,
        distanceKm: Double,
        durationSeconds: Int,
        card: CertificationCardDesign,
        image: MultipartFile?,
    ): CreateCertificationResponse {
        certificationValidator.validateCard(card, image)

        val distinctRaceIds = raceIds.distinct()
        val races = raceBo.findActiveRaceChallengeInfos(distinctRaceIds)
        val today = LocalDate.now(DateTimeUtils.SEOUL_ZONE)
        val weekNumber = certificationValidator.validateSameOpenWeek(distinctRaceIds, races, today)
        val mission = ChallengeMission.ofWeekNumber(weekNumber)
        val myCertificationRaces = certificationRaceRepository
            .findMyCertificationRacesInWeek(memberId, distinctRaceIds, weekNumber)

        certificationValidator.validateRemainingCertification(myCertificationRaces, mission, today)

        // S3 업로드는 DB 롤백으로 되돌아가지 않으므로 검사를 모두 통과한 뒤에 올린다.
        // 이후 저장이 실패하면 S3 객체만 남지만, 어떤 row 도 참조하지 않아 화면에 드러나지 않는다.
        val mediaId = image?.let { mediaBo.uploadMedia(memberId, it) }

        val certification = certificationRepository.saveCertification(
            Certification(
                memberId = memberId,
                runDate = today,
                distanceM = DistanceUtils.toDistanceM(distanceKm),
                durationSec = durationSeconds,
                mediaId = mediaId,
                cardTemplate = card.template,
                cardColorIndex = card.colorIndex,
                cardRecord = card.record,
                cardStickers = card.stickers,
            ),
        )
        val certificationId = certification.id!!

        certificationRaceRepository.saveCertificationRaces(
            races.map {
                CertificationRace(
                    certificationId = certificationId,
                    raceId = it.id,
                    memberId = memberId,
                    weekNumber = weekNumber,
                    runDate = today,
                )
            },
        )
        raceBo.saveRaceInterestsIgnoringDuplicate(memberId, distinctRaceIds)

        val previousCountByRaceId = myCertificationRaces.groupingBy { it.raceId }.eachCount()
        return CreateCertificationResponse(
            certificationId = certificationId,
            weekNumber = weekNumber,
            races = races.map {
                val myCertificationCount = previousCountByRaceId.getOrDefault(it.id, 0) + 1
                CertifiedRaceResponse(
                    raceId = it.id,
                    name = it.name,
                    startAt = it.startAt,
                    myCertificationCount = myCertificationCount,
                    requiredCount = mission.requiredCount,
                    weekAchievedByMe = myCertificationCount >= mission.requiredCount,
                )
            },
        )
    }
}
