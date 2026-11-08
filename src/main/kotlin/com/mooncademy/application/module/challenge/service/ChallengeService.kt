package com.mooncademy.application.module.challenge.service

import com.mooncademy.application.config.response.success.CustomPageImpl
import com.mooncademy.application.module.challenge.bo.CertificationFeedBo
import com.mooncademy.application.module.challenge.bo.ChallengeSchedule
import com.mooncademy.application.module.challenge.dto.CertificationFeedResponse
import com.mooncademy.application.module.challenge.dto.ChallengePreviousWeekResponse
import com.mooncademy.application.module.challenge.dto.ChallengeSummaryResponse
import com.mooncademy.application.module.challenge.dto.ChallengeWeekResponse
import com.mooncademy.application.module.challenge.dto.HomeCertificationFeedResponse
import com.mooncademy.application.module.challenge.dto.TodayCertifiedMemberResponse
import com.mooncademy.application.module.challenge.enums.ChallengeMission
import com.mooncademy.application.module.challenge.repository.CertificationRaceRepository
import com.mooncademy.application.module.member.bo.MemberBo
import com.mooncademy.application.module.race.bo.RaceBo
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
    private val raceBo: RaceBo,
    private val memberBo: MemberBo,
) {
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
            currentWeek = currentWeekNumber?.let { toChallengeWeekResponse(raceId, raceDate, it, memberId, today) },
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

    /** 참여 중인 챌린지가 있으면 그 대회들, 없으면 아직 끝나지 않은 대회 전체의 최신 인증을 내려 준다. 내 인증은 뺀다. */
    @Transactional(readOnly = true)
    fun getHomeCertificationFeed(memberId: Long?): HomeCertificationFeedResponse {
        val today = LocalDate.now(DateTimeUtils.SEOUL_ZONE)
        val myChallengeRaces = memberId?.let { findMyChallengeRaces(it, today) }.orEmpty()
        val targetRaces = myChallengeRaces.ifEmpty { raceBo.findUpcomingRaceChallengeInfos(today) }

        return HomeCertificationFeedResponse(
            personalized = myChallengeRaces.isNotEmpty(),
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

    private fun toChallengeWeekResponse(
        raceId: Long,
        raceDate: LocalDate,
        weekNumber: Int,
        memberId: Long?,
        today: LocalDate,
    ): ChallengeWeekResponse {
        val mission = ChallengeMission.ofWeekNumber(weekNumber)
        val weekAchievedCount = certificationRaceRepository.findMemberCertificationCountsInWeek(raceId, weekNumber)
            .count { it >= mission.requiredCount }
        val myCertificationRaces = memberId
            ?.let { certificationRaceRepository.findMyCertificationRacesInRace(it, raceId) }
            .orEmpty()
        val myCertificationCount = myCertificationRaces.count { it.weekNumber == weekNumber }
        val certifiedTodayByMe = myCertificationRaces.any { it.runDate == today }
        val weekAchievedByMe = myCertificationCount >= mission.requiredCount

        return ChallengeWeekResponse(
            weekNumber = weekNumber,
            missionTitle = mission.title,
            missionDescription = mission.description,
            startDate = ChallengeSchedule.findWeekStartDate(raceDate, weekNumber),
            endDate = ChallengeSchedule.findWeekEndDate(raceDate, weekNumber),
            requiredCount = mission.requiredCount,
            todayCertifiedCount = certificationRaceRepository.countCertifiedMembersOn(raceId, today),
            todayCertifiedMembers = findTodayCertifiedMembers(raceId, today),
            weekAchievedCount = weekAchievedCount,
            goalCount = (weekAchievedCount / GOAL_UNIT + 1) * GOAL_UNIT,
            myCertificationCount = myCertificationCount,
            certifiedTodayByMe = certifiedTodayByMe,
            weekAchievedByMe = weekAchievedByMe,
            certifiableToday = !ChallengeSchedule.isFinalWeekBeforeRaceDay(weekNumber, raceDate, today) &&
                !certifiedTodayByMe &&
                !weekAchievedByMe,
        )
    }

    private fun findTodayCertifiedMembers(raceId: Long, today: LocalDate): List<TodayCertifiedMemberResponse> {
        val memberIds = certificationRaceRepository.findLatestCertifiedMemberIdsOn(raceId, today,
            TODAY_CERTIFIED_MEMBER_LIMIT)
        val memberNameById = memberBo.findMemberNames(memberIds)

        return memberIds.map { memberId ->
            TodayCertifiedMemberResponse(memberId = memberId, memberName = memberNameById[memberId]) }
    }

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
        // 목표 인원은 달성자 수 기준 5명 단위로 올라간다
        private const val GOAL_UNIT = 5
        private const val HOME_FEED_SIZE = 6L
        private const val TODAY_CERTIFIED_MEMBER_LIMIT = 4L
    }
}
