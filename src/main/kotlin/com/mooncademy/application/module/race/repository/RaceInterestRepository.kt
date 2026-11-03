package com.mooncademy.application.module.race.repository

import com.mooncademy.application.module.race.dto.MyRaceInterestResponse
import com.mooncademy.application.module.race.repositoryimpl.RaceInterestRepositorySupport
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.time.LocalDateTime

@Component
class RaceInterestRepository(
    private val raceInterestJpaRepository: RaceInterestJpaRepository,
    private val raceInterestRepositorySupport: RaceInterestRepositorySupport,
) {
    fun saveRaceInterestIgnoringDuplicate(memberId: Long, raceId: Long) {
        raceInterestJpaRepository.insertRaceInterestIgnoringDuplicate(memberId, raceId, LocalDateTime.now())
    }

    fun findMyRaceInterests(memberId: Long, today: LocalDate): List<MyRaceInterestResponse> =
        raceInterestRepositorySupport.findMyRaceInterests(memberId, today)
}
