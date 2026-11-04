package com.mooncademy.application.module.race.bo

import com.mooncademy.application.module.race.dto.RaceChallengeInfo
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

    fun findRaceChallengeInfoIncludingDeleted(raceId: Long): RaceChallengeInfo? =
        raceRepository.findRaceChallengeInfoIncludingDeleted(raceId)
}
