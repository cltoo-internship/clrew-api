package com.mooncademy.application.module.race.bo

import com.mooncademy.application.module.member.enums.RunningKeyword
import com.mooncademy.application.module.race.dto.RaceChallengeInfo
import com.mooncademy.application.module.race.enums.RaceSort
import com.mooncademy.application.module.race.repository.RaceRepository
import org.springframework.stereotype.Component
import java.time.LocalDate

@Component
class RaceBo(
    private val raceRepository: RaceRepository,
) {
    fun findActiveRaceChallengeInfos(raceIds: List<Long>): List<RaceChallengeInfo> =
        raceRepository.findActiveRaceChallengeInfos(raceIds)

    fun findUpcomingRaceChallengeInfos(today: LocalDate): List<RaceChallengeInfo> =
        raceRepository.findUpcomingRaceChallengeInfos(today)

    /** 관심 키워드에 맞는 아직 끝나지 않은 대회를 대회일 순으로 */
    fun findUpcomingRaceChallengeInfosMatching(
        keywords: Set<RunningKeyword>,
        today: LocalDate,
    ): List<RaceChallengeInfo> =
        raceRepository.findAllUpcomingRaceSummaries(null, today, RaceSort.DDAY, openOnly = false)
            .filter { RaceInterestKeywordMatcher.matches(keywords, it) }
            .map { RaceChallengeInfo(id = it.id, name = it.name, startAt = it.startAt) }

    fun findRaceChallengeInfosStartingBetween(fromDate: LocalDate, toDate: LocalDate): List<RaceChallengeInfo> =
        raceRepository.findRaceChallengeInfosStartingBetween(fromDate, toDate)

    fun findRaceChallengeInfoIncludingDeleted(raceId: Long): RaceChallengeInfo? =
        raceRepository.findRaceChallengeInfoIncludingDeleted(raceId)
}
