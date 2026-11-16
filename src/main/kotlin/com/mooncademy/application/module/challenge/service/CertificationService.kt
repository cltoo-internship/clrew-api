package com.mooncademy.application.module.challenge.service

import com.mooncademy.application.module.challenge.bo.ChallengeSchedule
import com.mooncademy.application.module.challenge.dto.CertifiableRaceResponse
import com.mooncademy.application.module.challenge.dto.CertifiableWeekResponse
import com.mooncademy.application.module.challenge.dto.CertificationCardDesign
import com.mooncademy.application.module.challenge.dto.CertifiedRaceResponse
import com.mooncademy.application.module.challenge.dto.CreateCertificationResponse
import com.mooncademy.application.module.challenge.entity.Certification
import com.mooncademy.application.module.challenge.entity.CertificationRace
import com.mooncademy.application.module.challenge.enums.ChallengeMission
import com.mooncademy.application.module.challenge.exception.ChallengeException
import com.mooncademy.application.module.challenge.repository.CertificationRaceRepository
import com.mooncademy.application.module.challenge.repository.CertificationRepository
import com.mooncademy.application.module.challenge.validator.CertificationValidator
import com.mooncademy.application.module.media.bo.MediaBo
import com.mooncademy.application.module.race.bo.RaceBo
import com.mooncademy.application.module.race.bo.RaceBookmarkBo
import com.mooncademy.application.module.race.dto.RaceChallengeInfo
import com.mooncademy.application.util.DateTimeUtils
import com.mooncademy.application.util.DistanceUtils
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import java.time.LocalDate
import java.time.LocalDateTime

@Service
class CertificationService(
    private val certificationRepository: CertificationRepository,
    private val certificationRaceRepository: CertificationRaceRepository,
    private val certificationValidator: CertificationValidator,
    private val raceBo: RaceBo,
    private val raceBookmarkBo: RaceBookmarkBo,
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
        val now = LocalDateTime.now(DateTimeUtils.SEOUL_ZONE)
        val today = now.toLocalDate()
        val weekNumber = certificationValidator.validateSameOpenWeek(distinctRaceIds, races, now)
        val mission = ChallengeMission.ofWeekNumber(weekNumber)
        val myCertificationRaces = certificationRaceRepository
            .findMyCertificationRacesInWeek(memberId, distinctRaceIds, weekNumber)

        certificationValidator.validateRemainingCertification(myCertificationRaces, mission, today)
        // 러닝 인증은 대회 · 주차와 관계없이 하루 1번이다
        if (certificationRaceRepository.findMyCertificationIdOn(memberId, today) != null) {
            throw ChallengeException.CertificationRaceDuplicatedException()
        }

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
        raceBookmarkBo.bookmarkRacesForMember(memberId, distinctRaceIds.toSet())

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

    /**
     * 인증한 적 있거나 관심 등록한 대회와 includeRaceId 의 대회를 지금 주차별로 묶는다. 관심 대회도 넣어야 첫 인증을 고를 수 있다.
     * 주차와 대회 모두 대회일이 가까운 순이다.
     */
    @Transactional(readOnly = true)
    fun getCertifiableRaces(memberId: Long, includeRaceId: Long?): List<CertifiableWeekResponse> {
        val today = LocalDate.now(DateTimeUtils.SEOUL_ZONE)
        val myCertificationRaces = certificationRaceRepository.findMyCertificationRaces(memberId)
        val bookmarkedRaceIds = raceBookmarkBo.findBookmarkedRaceChallengeInfos(memberId, today).map { it.id }
        val raceIds = (myCertificationRaces.map { it.raceId } + bookmarkedRaceIds + listOfNotNull(includeRaceId))
            .distinct()
        if (raceIds.isEmpty()) {
            return emptyList()
        }

        // 인증은 대회와 관계없이 하루 1번이라 오늘 인증했으면 모든 대회가 오늘 인증한 상태다
        val certifiedToday = myCertificationRaces.any { it.runDate == today }
        return raceBo.findActiveRaceChallengeInfos(raceIds)
            .groupBy { ChallengeSchedule.findWeekNumber(it.startAt.toLocalDate(), today) }
            .mapNotNull { (weekNumber, races) ->
                weekNumber?.let { toCertifiableWeekResponse(it, races, myCertificationRaces, certifiedToday) }
            }
    }

    private fun toCertifiableWeekResponse(
        weekNumber: Int,
        races: List<RaceChallengeInfo>,
        myCertificationRaces: List<CertificationRace>,
        certifiedToday: Boolean,
    ): CertifiableWeekResponse {
        val mission = ChallengeMission.ofWeekNumber(weekNumber)
        val myCertificationRacesByRaceId = myCertificationRaces
            .filter { it.weekNumber == weekNumber }
            .groupBy { it.raceId }

        return CertifiableWeekResponse(
            weekNumber = weekNumber,
            missionTitle = mission.title,
            races = races.map { race ->
                val myCertificationRacesInWeek = myCertificationRacesByRaceId[race.id].orEmpty()
                CertifiableRaceResponse(
                    raceId = race.id,
                    name = race.name,
                    startAt = race.startAt,
                    certificationClosedAt = ChallengeSchedule.findCertificationClosedAt(race.startAt.toLocalDate()),
                    myCertificationCount = myCertificationRacesInWeek.size,
                    requiredCount = mission.requiredCount,
                    certifiedTodayByMe = certifiedToday,
                    weekAchievedByMe = myCertificationRacesInWeek.size >= mission.requiredCount,
                )
            },
        )
    }
}
