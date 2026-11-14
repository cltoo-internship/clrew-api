package com.mooncademy.application.module.challenge.bo

import com.mooncademy.application.module.challenge.dto.ChallengeWeekResponse
import com.mooncademy.application.module.challenge.dto.TodayCertifiedMemberResponse
import com.mooncademy.application.module.challenge.entity.CertificationRace
import com.mooncademy.application.module.challenge.enums.ChallengeMission
import com.mooncademy.application.module.challenge.repository.CertificationRaceRepository
import com.mooncademy.application.module.member.bo.MemberBo
import com.mooncademy.application.module.race.dto.RaceChallengeInfo
import org.springframework.stereotype.Component
import java.time.LocalDate

// 진행 중인 주차의 챌린지 현황. 이벤트 상세(E4)와 커뮤니티 탭 함께 달려요(E5-2)가 같은 값을 쓴다
@Component
class ChallengeWeekBo(
    private val certificationRaceRepository: CertificationRaceRepository,
    private val memberBo: MemberBo,
) {
    /**
     * 대회 id 별 진행 중인 주차 현황. 챌린지 시작 전이거나 끝난 대회는 결과에 없다.
     * 대회 수와 관계없이 쿼리 5번(주차별 인증 횟수 · 내 인증 · 오늘 내 인증 여부 · 오늘 인증 · 닉네임)으로 끝난다.
     * memberId 가 null 이면 비회원이라 내 값은 0 과 false 로 내려 준다.
     */
    fun findCurrentWeeks(
        races: List<RaceChallengeInfo>,
        memberId: Long?,
        today: LocalDate,
    ): Map<Long, ChallengeWeekResponse> {
        val weekNumberByRaceId = races
            .mapNotNull { race ->
                ChallengeSchedule.findWeekNumber(race.startAt.toLocalDate(), today)?.let { race.id to it }
            }
            .toMap()
        if (weekNumberByRaceId.isEmpty()) {
            return emptyMap()
        }
        val raceIds = weekNumberByRaceId.keys.toList()

        val memberCertificationCountsByRaceId = certificationRaceRepository
            .findMemberCertificationCountsInWeeks(weekNumberByRaceId)
            .groupBy(keySelector = { it.raceId }, valueTransform = { it.certificationCount })
        val myCertificationRacesByRaceId = memberId
            ?.let { certificationRaceRepository.findMyCertificationRacesInRaces(it, raceIds) }
            .orEmpty()
            .groupBy { it.raceId }
        // 오늘 인증 행을 모두 가져와 인원 수와 최근 인증 회원을 함께 구한다.
        // 대회별 하루 인증은 많아야 수십 명이라 count 쿼리를 따로 두지 않는다
        val todayCertificationRacesByRaceId = certificationRaceRepository
            .findCertificationRacesOn(raceIds, today)
            .groupBy { it.raceId }
        val myTodayCertificationId = memberId?.let { certificationRaceRepository.findMyCertificationIdOn(it, today) }
        val memberNameById = memberBo.findMemberNames(
            todayCertificationRacesByRaceId.values.flatMap { todayCertificationRaces ->
                todayCertificationRaces.take(TODAY_CERTIFIED_MEMBER_LIMIT).map { it.memberId }
            },
        )

        return races
            .filter { it.id in weekNumberByRaceId }
            .associate { race ->
                race.id to toChallengeWeekResponse(
                    raceDate = race.startAt.toLocalDate(),
                    weekNumber = weekNumberByRaceId.getValue(race.id),
                    memberCertificationCounts = memberCertificationCountsByRaceId[race.id].orEmpty(),
                    myCertificationRaces = myCertificationRacesByRaceId[race.id].orEmpty(),
                    todayCertificationRaces = todayCertificationRacesByRaceId[race.id].orEmpty(),
                    memberNameById = memberNameById,
                    myTodayCertificationId = myTodayCertificationId,
                    today = today,
                )
            }
    }

    private fun toChallengeWeekResponse(
        raceDate: LocalDate,
        weekNumber: Int,
        memberCertificationCounts: List<Long>,
        myCertificationRaces: List<CertificationRace>,
        todayCertificationRaces: List<CertificationRace>,
        memberNameById: Map<Long, String>,
        myTodayCertificationId: Long?,
        today: LocalDate,
    ): ChallengeWeekResponse {
        val mission = ChallengeMission.ofWeekNumber(weekNumber)
        val weekAchievedCount = memberCertificationCounts.count { it >= mission.requiredCount }
        val myCertificationCount = myCertificationRaces.count { it.weekNumber == weekNumber }
        // 인증은 대회와 관계없이 하루 1번이라 다른 대회로 오늘 인증했어도 오늘 인증한 것이다
        val certifiedTodayByMe = myTodayCertificationId != null
        val weekAchievedByMe = myCertificationCount >= mission.requiredCount

        return ChallengeWeekResponse(
            weekNumber = weekNumber,
            missionTitle = mission.title,
            missionDescription = mission.description,
            startDate = ChallengeSchedule.findWeekStartDate(raceDate, weekNumber),
            endDate = ChallengeSchedule.findWeekEndDate(raceDate, weekNumber),
            requiredCount = mission.requiredCount,
            // (race_id, member_id, run_date) 유니크라 오늘 인증 행 수가 곧 오늘 인증한 회원 수다
            todayCertifiedCount = todayCertificationRaces.size.toLong(),
            weekAchievedCount = weekAchievedCount,
            todayCertifiedMembers = todayCertificationRaces
                .take(TODAY_CERTIFIED_MEMBER_LIMIT)
                .map { TodayCertifiedMemberResponse(memberId = it.memberId, memberName = memberNameById[it.memberId]) },
            goalCount = (weekAchievedCount / GOAL_UNIT + 1) * GOAL_UNIT,
            myCertificationCount = myCertificationCount,
            certifiedTodayByMe = certifiedTodayByMe,
            todayCertificationId = myTodayCertificationId,
            weekAchievedByMe = weekAchievedByMe,
            certifiableToday = !ChallengeSchedule.isFinalWeekBeforeRaceDay(weekNumber, raceDate, today) &&
                !certifiedTodayByMe &&
                !weekAchievedByMe,
        )
    }

    companion object {
        // 목표 인원은 달성자 수 기준 5명 단위로 올라간다
        private const val GOAL_UNIT = 5

        // 시안 E5 "오늘 인증 인원: 프로필 최대 4개 겹침"
        private const val TODAY_CERTIFIED_MEMBER_LIMIT = 4
    }
}
