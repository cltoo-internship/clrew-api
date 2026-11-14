package com.mooncademy.application.module.challenge.service

import com.mooncademy.application.module.challenge.bo.CertificationReactionBo
import com.mooncademy.application.module.challenge.bo.ChallengeSchedule
import com.mooncademy.application.module.challenge.bo.ChallengeWeekBo
import com.mooncademy.application.module.challenge.dto.BookmarkedRaceChallengeResponse
import com.mooncademy.application.module.challenge.dto.CertificationCardDesign
import com.mooncademy.application.module.challenge.dto.CertificationReactionResponse
import com.mooncademy.application.module.challenge.dto.MyCertificationResponse
import com.mooncademy.application.module.challenge.dto.MyCertificationWeekResponse
import com.mooncademy.application.module.challenge.dto.MyCertifiedRaceResponse
import com.mooncademy.application.module.challenge.dto.MyCertifiedRaceSummary
import com.mooncademy.application.module.challenge.dto.MyCertifiedRacesResponse
import com.mooncademy.application.module.challenge.dto.MyChallengeRaceResponse
import com.mooncademy.application.module.challenge.dto.MyRaceCertificationsResponse
import com.mooncademy.application.module.challenge.entity.Certification
import com.mooncademy.application.module.challenge.entity.CertificationRace
import com.mooncademy.application.module.challenge.enums.ChallengeMission
import com.mooncademy.application.module.challenge.exception.ChallengeException
import com.mooncademy.application.module.challenge.repository.CertificationRaceRepository
import com.mooncademy.application.module.challenge.repository.CertificationRepository
import com.mooncademy.application.module.media.bo.MediaBo
import com.mooncademy.application.module.race.bo.RaceBo
import com.mooncademy.application.module.race.bo.RaceBookmarkBo
import com.mooncademy.application.module.race.dto.RaceChallengeInfo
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
    private val certificationReactionBo: CertificationReactionBo,
    private val challengeWeekBo: ChallengeWeekBo,
    private val raceBo: RaceBo,
    private val raceBookmarkBo: RaceBookmarkBo,
    private val mediaBo: MediaBo,
) {
    /**
     * 내가 한 번이라도 인증한 대회를 최근 인증 순(같은 날이면 대회명 순)으로, 대회마다 가장 최근 인증이 속한 주차의 인증카드와 함께 준다.
     * 여러 대회를 함께 인증한 카드는 대회마다 보이지만 총 인증 수에는 한 번만 센다.
     */
    @Transactional(readOnly = true)
    fun getMyCertifiedRaces(memberId: Long): MyCertifiedRacesResponse {
        val raceSummaries = certificationRaceRepository.findMyCertifiedRaces(memberId)
            .sortedWith(
                compareByDescending<MyCertifiedRaceSummary> { it.latestRunDate }
                    .thenBy { it.name }
                    .thenBy { it.raceId },
            )
        val myCertificationRacesByRaceId = certificationRaceRepository.findMyCertificationRaces(memberId)
            .groupBy { it.raceId }
        val latestWeekCertificationRacesByRaceId = myCertificationRacesByRaceId.mapValues { (_, certificationRaces) ->
            val latestWeekNumber = certificationRaces.maxBy { it.runDate }.weekNumber
            certificationRaces.filter { it.weekNumber == latestWeekNumber }
        }
        val latestWeekCertificationIds = latestWeekCertificationRacesByRaceId.values.flatten()
            .map { it.certificationId }
            .distinct()
        val certificationById = certificationRepository.findCertifications(latestWeekCertificationIds)
            .associateBy { it.id!! }
        val imageUrlByMediaId = mediaBo.findAccessUrlByMediaId(certificationById.values.mapNotNull { it.mediaId })
        val reactionsByCertificationId =
            certificationReactionBo.findReactionsByCertificationId(certificationById.keys.toList(), memberId)

        return MyCertifiedRacesResponse(
            totalCertificationCount = myCertificationRacesByRaceId.values.flatten()
                .map { it.certificationId }
                .distinct()
                .size
                .toLong(),
            races = raceSummaries.map { summary ->
                val latestWeekCertificationRaces = latestWeekCertificationRacesByRaceId.getValue(summary.raceId)
                MyCertifiedRaceResponse(
                    raceId = summary.raceId,
                    name = summary.name,
                    startAt = summary.startAt,
                    myCertificationCount = summary.myCertificationCount,
                    latestRunDate = summary.latestRunDate,
                    latestWeek = toMyCertificationWeekResponse(
                        latestWeekCertificationRaces.first().weekNumber,
                        RaceChallengeInfo(id = summary.raceId, name = summary.name, startAt = summary.startAt),
                        latestWeekCertificationRaces,
                        certificationById,
                        imageUrlByMediaId,
                        reactionsByCertificationId,
                    ),
                )
            },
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
        val reactionsByCertificationId =
            certificationReactionBo.findReactionsByCertificationId(certificationById.keys.toList(), memberId)
        val weeks = myCertificationRaces
            .groupBy { it.weekNumber }
            .toSortedMap(reverseOrder())
            .map { (weekNumber, certificationRacesInWeek) ->
                toMyCertificationWeekResponse(
                    weekNumber,
                    race,
                    certificationRacesInWeek,
                    certificationById,
                    imageUrlByMediaId,
                    reactionsByCertificationId,
                )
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
        // 여러 대회를 함께 인증한 카드는 대회일이 가장 가까운 대회로 표시한다. 같은 주차 대회끼리만 함께 인증할 수 있어 주차는 같다
        val certificationRaces = certificationRaceRepository.findCertificationRaces(listOf(certificationId))
        val race = certificationRaces
            .mapNotNull { raceBo.findRaceChallengeInfoIncludingDeleted(it.raceId) }
            .minWithOrNull(compareBy<RaceChallengeInfo>({ it.startAt }, { it.id }))
            ?: throw RaceException.RaceNotFoundException()
        val imageUrlByMediaId = mediaBo.findAccessUrlByMediaId(listOfNotNull(certification.mediaId))
        val reactionsByCertificationId =
            certificationReactionBo.findReactionsByCertificationId(listOf(certificationId), memberId)

        return toMyCertificationResponse(
            certification,
            certificationRaces.first().weekNumber,
            race,
            imageUrlByMediaId,
            reactionsByCertificationId,
        )
    }

    /** 인증한 적 있고 아직 끝나지 않은 대회. raceBo.findActiveRaceChallengeInfos 가 대회일 순으로 돌려준다. */
    @Transactional(readOnly = true)
    fun getMyChallengeRaces(memberId: Long): List<MyChallengeRaceResponse> {
        val myCertificationRacesByRaceId = certificationRaceRepository.findMyCertificationRaces(memberId)
            .groupBy { it.raceId }
        if (myCertificationRacesByRaceId.isEmpty()) {
            return emptyList()
        }

        val today = LocalDate.now(DateTimeUtils.SEOUL_ZONE)
        // 인증은 대회와 관계없이 하루 1번이라 오늘 인증이 있으면 모든 대회가 오늘 인증한 상태다
        val myTodayCertificationId = myCertificationRacesByRaceId.values.flatten()
            .firstOrNull { it.runDate == today }
            ?.certificationId
        return raceBo.findActiveRaceChallengeInfos(myCertificationRacesByRaceId.keys.toList())
            .filter { !it.startAt.toLocalDate().isBefore(today) }
            .map {
                toMyChallengeRaceResponse(
                    it,
                    myCertificationRacesByRaceId.getValue(it.id),
                    myTodayCertificationId,
                    today,
                )
            }
    }

    /** 관심 등록한 대회 중 진행 중인 주차가 있는 대회를 대회일 가까운 순으로. 시작 전, 종료된 대회는 빠진다. */
    @Transactional(readOnly = true)
    fun getBookmarkedRaceChallenges(memberId: Long): List<BookmarkedRaceChallengeResponse> {
        val today = LocalDate.now(DateTimeUtils.SEOUL_ZONE)
        val bookmarkedRaces = raceBookmarkBo.findBookmarkedRaceChallengeInfos(memberId, today)
        val currentWeekByRaceId = challengeWeekBo.findCurrentWeeks(bookmarkedRaces, memberId, today)

        return bookmarkedRaces.mapNotNull { race ->
            currentWeekByRaceId[race.id]?.let { currentWeek ->
                BookmarkedRaceChallengeResponse(
                    raceId = race.id,
                    name = race.name,
                    startAt = race.startAt,
                    currentWeek = currentWeek,
                )
            }
        }
    }

    private fun toMyChallengeRaceResponse(
        race: RaceChallengeInfo,
        myCertificationRaces: List<CertificationRace>,
        myTodayCertificationId: Long?,
        today: LocalDate,
    ): MyChallengeRaceResponse {
        val raceDate = race.startAt.toLocalDate()
        val currentWeekNumber = ChallengeSchedule.findWeekNumber(raceDate, today)
        val mission = currentWeekNumber?.let { ChallengeMission.ofWeekNumber(it) }
        val myCertificationCountInWeek = myCertificationRaces.count { it.weekNumber == currentWeekNumber }
        val certifiedTodayByMe = myTodayCertificationId != null
        val weekAchievedByMe = mission != null && myCertificationCountInWeek >= mission.requiredCount

        return MyChallengeRaceResponse(
            raceId = race.id,
            name = race.name,
            startAt = race.startAt,
            currentWeekNumber = currentWeekNumber,
            missionTitle = mission?.title,
            certifiedTodayByMe = certifiedTodayByMe,
            todayCertificationId = myTodayCertificationId,
            myCertificationCountInWeek = myCertificationCountInWeek,
            requiredCount = mission?.requiredCount,
            weekAchievedByMe = weekAchievedByMe,
            certifiableToday = ChallengeSchedule.findCertifiableWeekNumber(raceDate, today) != null &&
                !certifiedTodayByMe &&
                !weekAchievedByMe,
        )
    }

    private fun toMyCertificationWeekResponse(
        weekNumber: Int,
        race: RaceChallengeInfo,
        certificationRacesInWeek: List<CertificationRace>,
        certificationById: Map<Long, Certification>,
        imageUrlByMediaId: Map<Long, String>,
        reactionsByCertificationId: Map<Long, List<CertificationReactionResponse>>,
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
                .map {
                    toMyCertificationResponse(
                        certificationById.getValue(it.certificationId),
                        weekNumber,
                        race,
                        imageUrlByMediaId,
                        reactionsByCertificationId,
                    )
                },
        )
    }

    private fun toMyCertificationResponse(
        certification: Certification,
        weekNumber: Int,
        race: RaceChallengeInfo,
        imageUrlByMediaId: Map<Long, String>,
        reactionsByCertificationId: Map<Long, List<CertificationReactionResponse>>,
    ): MyCertificationResponse {
        val certificationId = certification.id!!
        return MyCertificationResponse(
            id = certificationId,
            weekNumber = weekNumber,
            raceId = race.id,
            raceName = race.name,
            imageUrl = certification.mediaId?.let { imageUrlByMediaId[it] },
            card = CertificationCardDesign.of(certification),
            runDate = certification.runDate,
            distanceKm = DistanceUtils.toDistanceKm(certification.distanceM),
            durationSeconds = certification.durationSec,
            reactions = reactionsByCertificationId[certificationId].orEmpty(),
        )
    }
}
