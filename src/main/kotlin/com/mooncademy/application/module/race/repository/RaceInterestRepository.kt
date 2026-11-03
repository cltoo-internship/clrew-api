package com.mooncademy.application.module.race.repository

import org.springframework.stereotype.Component
import java.time.LocalDateTime

@Component
class RaceInterestRepository(
    private val raceInterestJpaRepository: RaceInterestJpaRepository,
) {
    fun saveRaceInterestIgnoringDuplicate(memberId: Long, raceId: Long) {
        raceInterestJpaRepository.insertRaceInterestIgnoringDuplicate(memberId, raceId, LocalDateTime.now())
    }
}
