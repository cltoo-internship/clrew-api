package com.mooncademy.application.module.challenge.service

import com.mooncademy.application.module.challenge.bo.ChallengeSchedule
import com.mooncademy.application.module.challenge.dto.CertificationCardDesign
import com.mooncademy.application.module.challenge.dto.MyCertificationResponse
import com.mooncademy.application.module.challenge.dto.MyCertificationWeekResponse
import com.mooncademy.application.module.challenge.dto.MyCertifiedRacesResponse
import com.mooncademy.application.module.challenge.dto.MyRaceCertificationsResponse
import com.mooncademy.application.module.challenge.entity.Certification
import com.mooncademy.application.module.challenge.entity.CertificationRace
import com.mooncademy.application.module.challenge.enums.ChallengeMission
import com.mooncademy.application.module.challenge.exception.ChallengeException
import com.mooncademy.application.module.challenge.repository.CertificationRaceRepository
import com.mooncademy.application.module.challenge.repository.CertificationRepository
import com.mooncademy.application.module.media.bo.MediaBo
import com.mooncademy.application.module.race.bo.RaceBo
import com.mooncademy.application.module.race.exception.RaceException
import com.mooncademy.application.util.DateTimeUtils
import com.mooncademy.application.util.DistanceUtils
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
class MyChallengeService(
    private val certificationRepository: CertificationRepository,
    private val certificationRaceRepository: CertificationRaceRepository,
    private val raceBo: RaceBo,
    private val mediaBo: MediaBo,
) {
    /** 내가 한 번이라도 인증한 대회. 진행 중인 대회(대회일 가까운 순) 다음에 종료된 대회(최근 순)가 온다. */
    @Transactional(readOnly = true)
    fun getMyCertifiedRaces(memberId: Long): MyCertifiedRacesResponse {
        val today = LocalDate.now(DateTimeUtils.SEOUL_ZONE)
        // certificationRaceRepository.findMyCertifiedRaces 가 대회일 오름차순이라 종료된 대회만 뒤집으면 된다
        val (inProgressRaces, finishedRaces) = certificationRaceRepository.findMyCertifiedRaces(memberId)
            .partition { !it.startAt.toLocalDate().isBefore(today) }
        val races = inProgressRaces + finishedRaces.reversed()

        return MyCertifiedRacesResponse(
            totalCertificationCount = races.sumOf { it.myCertificationCount },
            races = races,
        )
    }

    /** 한 대회에 남긴 내 인증을 최신 주차부터 주차별로 묶는다. 인증이 없는 주차는 응답에 없다. */
    @Transactional(readOnly = true)
    fun getMyRaceCertifications(memberId: Long, raceId: Long): MyRaceCertificationsResponse {
        val myCertificationRaces = certificationRaceRepository.findMyCertificationRacesInRace(memberId, raceId)
        if (myCertificationRaces.isEmpty()) {
            throw ChallengeException.CertifiedRaceNotFoundException()
        }
        val race = raceBo.findRaceChallengeInfoIncludingDeleted(raceId) ?: throw RaceException.RaceNotFoundException()

        val certificationById = certificationRepository
            .findCertifications(myCertificationRaces.map { it.certificationId })
            .associateBy { it.id!! }
        val imageUrlByMediaId = mediaBo.findAccessUrlByMediaId(certificationById.values.mapNotNull { it.mediaId })
        val weeks = myCertificationRaces
            .groupBy { it.weekNumber }
            .toSortedMap(reverseOrder())
            .map { (weekNumber, certificationRacesInWeek) ->
                toMyCertificationWeekResponse(weekNumber, certificationRacesInWeek, certificationById, imageUrlByMediaId)
            }
        val today = LocalDate.now(DateTimeUtils.SEOUL_ZONE)

        return MyRaceCertificationsResponse(
            raceId = race.id,
            name = race.name,
            startAt = race.startAt,
            firstWeekNumber = myCertificationRaces.minOf { it.weekNumber },
            currentWeekNumber = ChallengeSchedule.findWeekNumber(race.startAt.toLocalDate(), today),
            certificationCount = myCertificationRaces.size,
            totalDistanceKm = DistanceUtils.toDistanceKm(certificationById.values.sumOf { it.distanceM }),
            achievedWeekNumbers = weeks.filter { it.weekAchievedByMe }.map { it.weekNumber }.sorted(),
            weeks = weeks,
        )
    }

    /** 본인 인증만 돌려준다. 다른 회원의 인증은 없는 인증과 같게 404 로 응답한다. */
    @Transactional(readOnly = true)
    fun getMyCertification(memberId: Long, certificationId: Long): MyCertificationResponse {
        val certification = certificationRepository.findMyCertification(memberId, certificationId)
            ?: throw ChallengeException.CertificationNotFoundException()
        val imageUrlByMediaId = mediaBo.findAccessUrlByMediaId(listOfNotNull(certification.mediaId))

        return toMyCertificationResponse(certification, imageUrlByMediaId)
    }

    private fun toMyCertificationWeekResponse(
        weekNumber: Int,
        certificationRacesInWeek: List<CertificationRace>,
        certificationById: Map<Long, Certification>,
        imageUrlByMediaId: Map<Long, String>,
    ): MyCertificationWeekResponse {
        val mission = ChallengeMission.ofWeekNumber(weekNumber)
        return MyCertificationWeekResponse(
            weekNumber = weekNumber,
            missionTitle = mission.title,
            myCertificationCount = certificationRacesInWeek.size,
            requiredCount = mission.requiredCount,
            weekAchievedByMe = certificationRacesInWeek.size >= mission.requiredCount,
            // certification id 가 클수록 나중에 인증한 기록이다
            certifications = certificationRacesInWeek
                .sortedByDescending { it.certificationId }
                .map { toMyCertificationResponse(certificationById.getValue(it.certificationId), imageUrlByMediaId) },
        )
    }

    private fun toMyCertificationResponse(
        certification: Certification,
        imageUrlByMediaId: Map<Long, String>,
    ): MyCertificationResponse =
        MyCertificationResponse(
            id = certification.id!!,
            imageUrl = certification.mediaId?.let { imageUrlByMediaId[it] },
            card = CertificationCardDesign(
                template = certification.cardTemplate,
                colorIndex = certification.cardColorIndex,
                record = certification.cardRecord,
                stickers = certification.cardStickers,
            ),
            runDate = certification.runDate,
            distanceKm = DistanceUtils.toDistanceKm(certification.distanceM),
            durationSeconds = certification.durationSec,
        )
}
