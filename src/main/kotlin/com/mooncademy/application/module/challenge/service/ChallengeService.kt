package com.mooncademy.application.module.challenge.service

import com.mooncademy.application.config.response.success.CustomPageImpl
import com.mooncademy.application.module.challenge.bo.CertificationFeedBo
import com.mooncademy.application.module.challenge.bo.ChallengeSchedule
import com.mooncademy.application.module.challenge.bo.ChallengeWeekBo
import com.mooncademy.application.module.challenge.dto.CertificationFeedResponse
import com.mooncademy.application.module.challenge.dto.ChallengePreviousWeekResponse
import com.mooncademy.application.module.challenge.dto.ChallengeSummaryResponse
import com.mooncademy.application.module.challenge.dto.HomeCertificationFeedResponse
import com.mooncademy.application.module.challenge.dto.RaceChallengeListItemResponse
import com.mooncademy.application.module.challenge.enums.ChallengeMission
import com.mooncademy.application.module.challenge.repository.CertificationRaceRepository
import com.mooncademy.application.module.member.enums.RunningKeyword
import com.mooncademy.application.module.race.bo.RaceBo
import com.mooncademy.application.module.race.bo.RaceBookmarkBo
import com.mooncademy.application.module.race.dto.RaceChallengeInfo
import com.mooncademy.application.module.race.exception.RaceException
import com.mooncademy.application.util.DateTimeUtils
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
class ChallengeService(
    private val certificationRaceRepository: CertificationRaceRepository,
    private val certificationFeedBo: CertificationFeedBo,
    private val challengeWeekBo: ChallengeWeekBo,
    private val raceBo: RaceBo,
    private val raceBookmarkBo: RaceBookmarkBo,
) {
    /**
     * 챌린지 기간(D-55 ~ 대회 당일)인 모든 대회. 내가 참여 중인 대회가 앞(대회일 순), 나머지가 다음(대회일 순),
     * 끝난 대회는 맨 뒤(최근 순)이며 끝난 대회는 내가 참여한 것만 담는다. memberId 가 null 이면 비회원이다.
     */
    @Transactional(readOnly = true)
    fun getRaceChallenges(memberId: Long?): List<RaceChallengeListItemResponse> {
        val today = LocalDate.now(DateTimeUtils.SEOUL_ZONE)
        val activeRaces = raceBo.findRaceChallengeInfosStartingBetween(
            today,
            ChallengeSchedule.findLatestRaceDateInChallenge(today),
        )
        val bookmarkedRaces = memberId?.let { raceBookmarkBo.findBookmarkedRaceChallengeInfos(it, today) }.orEmpty()
        val certifiedRaceIds = memberId
            ?.let { certificationRaceRepository.findMyCertificationRaces(it) }
            .orEmpty()
            .map { it.raceId }
            .distinct()
        val participatingRaceIds = certifiedRaceIds.toSet() + bookmarkedRaces.map { it.id }
        val currentWeekByRaceId = challengeWeekBo.findCurrentWeeks(activeRaces, memberId, today)
        val endedRaces = (bookmarkedRaces + findActiveRaceChallengeInfos(certifiedRaceIds))
            .distinctBy { it.id }
            .filter { it.startAt.toLocalDate().isBefore(today) }
            .sortedWith(compareByDescending<RaceChallengeInfo> { it.startAt }.thenByDescending { it.id })

        val (participatingRaces, otherRaces) = activeRaces.partition { it.id in participatingRaceIds }
        return (participatingRaces + otherRaces).map { race ->
            RaceChallengeListItemResponse(
                raceId = race.id,
                name = race.name,
                startAt = race.startAt,
                currentWeek = currentWeekByRaceId[race.id],
                participating = race.id in participatingRaceIds,
                ended = false,
            )
        } + endedRaces.map { race ->
            RaceChallengeListItemResponse(
                raceId = race.id,
                name = race.name,
                startAt = race.startAt,
                currentWeek = null,
                participating = true,
                ended = true,
            )
        }
    }

    private fun findActiveRaceChallengeInfos(raceIds: List<Long>): List<RaceChallengeInfo> =
        if (raceIds.isEmpty()) emptyList() else raceBo.findActiveRaceChallengeInfos(raceIds)

    /** memberId 가 null 이면 비회원이라 내 값은 0 과 false 로 내려 준다. */
    @Transactional(readOnly = true)
    fun getRaceChallenge(raceId: Long, memberId: Long?): ChallengeSummaryResponse {
        val race = findRace(raceId)
        val raceDate = race.startAt.toLocalDate()
        val today = LocalDate.now(DateTimeUtils.SEOUL_ZONE)
        val currentWeekNumber = ChallengeSchedule.findWeekNumber(raceDate, today)

        return ChallengeSummaryResponse(
            raceId = race.id,
            startDate = ChallengeSchedule.findChallengeStartDate(raceDate),
            endDate = raceDate,
            certificationClosedAt = ChallengeSchedule.findCertificationClosedAt(raceDate),
            finalCertifiedCount = certificationRaceRepository.countCertifiedMembers(raceId),
            // 챌린지 시작 전이거나 끝난 대회는 challengeWeekBo.findCurrentWeeks 결과에 없어 null 이 된다
            currentWeek = challengeWeekBo.findCurrentWeeks(listOf(race), memberId, today)[race.id],
            // 1주차에는 직전 주차가 없고, 대회가 끝나면 지난 주차 대신 최종 인증 인원을 보여 준다
            previousWeek = currentWeekNumber
                ?.takeIf { it > 1 }
                ?.let { toChallengePreviousWeekResponse(raceId, raceDate, it - 1) },
        )
    }

    /** 대회에 올라온 인증을 최신순으로 내려 준다. memberId 가 null 이면 비회원이다. */
    @Transactional(readOnly = true)
    fun getRaceCertifications(raceId: Long, memberId: Long?, pageable: Pageable): Page<CertificationFeedResponse> {
        val race = findRace(raceId)
        val certificationIdPage = certificationRaceRepository.findRaceCertificationIds(raceId, pageable)
        val certificationIds = certificationIdPage.content
        val certificationFeeds = certificationFeedBo.findCertificationFeeds(
            certificationIds,
            certificationIds.associateWith { race },
            memberId,
        )

        return CustomPageImpl(certificationFeeds, pageable, certificationIdPage.totalElements)
    }

    /**
     * 참여 중인 챌린지가 있으면 그 대회들, 없으면 interestKeywords 에 맞는 대회들, 그것도 없으면
     * 아직 끝나지 않은 대회 전체의 최신 인증을 내려 준다. 내 인증은 뺀다.
     */
    @Transactional(readOnly = true)
    fun getHomeCertificationFeed(memberId: Long?, interestKeywords: Set<RunningKeyword>): HomeCertificationFeedResponse {
        val today = LocalDate.now(DateTimeUtils.SEOUL_ZONE)
        val myChallengeRaces = memberId?.let { findMyChallengeRaces(it, today) }.orEmpty()
        val interestRaces = if (myChallengeRaces.isEmpty() && interestKeywords.isNotEmpty()) {
            raceBo.findUpcomingRaceChallengeInfosMatching(interestKeywords, today)
        } else {
            emptyList()
        }
        val targetRaces = myChallengeRaces
            .ifEmpty { interestRaces }
            .ifEmpty { raceBo.findUpcomingRaceChallengeInfos(today) }

        return HomeCertificationFeedResponse(
            personalized = myChallengeRaces.isNotEmpty() || interestRaces.isNotEmpty(),
            certifications = findLatestCertificationFeeds(targetRaces, memberId),
        )
    }

    private fun findMyChallengeRaces(memberId: Long, today: LocalDate): List<RaceChallengeInfo> {
        val raceIds = certificationRaceRepository.findMyCertificationRaces(memberId).map { it.raceId }.distinct()
        if (raceIds.isEmpty()) {
            return emptyList()
        }
        return raceBo.findActiveRaceChallengeInfos(raceIds).filter { !it.startAt.toLocalDate().isBefore(today) }
    }

    private fun findLatestCertificationFeeds(
        targetRaces: List<RaceChallengeInfo>,
        memberId: Long?,
    ): List<CertificationFeedResponse> {
        if (targetRaces.isEmpty()) {
            return emptyList()
        }

        val certificationIds = certificationRaceRepository
            .findLatestCertificationIds(targetRaces.map { it.id }, memberId, HOME_FEED_SIZE)
        if (certificationIds.isEmpty()) {
            return emptyList()
        }

        val raceIdsByCertificationId = certificationRaceRepository.findCertificationRaces(certificationIds)
            .groupBy(keySelector = { it.certificationId }, valueTransform = { it.raceId })
        // targetRaces 가 대회일 순이라, 여러 대회를 함께 인증한 카드는 대회일이 가장 가까운 대회로 표시된다
        val raceByCertificationId = certificationIds.associateWith { certificationId ->
            val raceIds = raceIdsByCertificationId.getValue(certificationId)
            targetRaces.first { it.id in raceIds }
        }

        return certificationFeedBo.findCertificationFeeds(certificationIds, raceByCertificationId, memberId)
    }

    private fun findRace(raceId: Long): RaceChallengeInfo =
        raceBo.findActiveRaceChallengeInfos(listOf(raceId)).singleOrNull()
            ?: throw RaceException.RaceNotFoundException()

    private fun toChallengePreviousWeekResponse(
        raceId: Long,
        raceDate: LocalDate,
        weekNumber: Int,
    ): ChallengePreviousWeekResponse {
        val mission = ChallengeMission.ofWeekNumber(weekNumber)

        return ChallengePreviousWeekResponse(
            weekNumber = weekNumber,
            missionTitle = mission.title,
            missionDescription = mission.description,
            // 지난 주차는 횟수와 관계없이 1번이라도 인증한 회원 수를 보여 준다
            certifiedCount = certificationRaceRepository.findMemberCertificationCountsInWeek(raceId, weekNumber).size,
            startDate = ChallengeSchedule.findWeekStartDate(raceDate, weekNumber),
            endDate = ChallengeSchedule.findWeekEndDate(raceDate, weekNumber),
        )
    }

    companion object {
        private const val HOME_FEED_SIZE = 6L
    }
}
