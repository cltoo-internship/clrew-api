package com.mooncademy.application.module.race.repository

import com.mooncademy.application.module.race.entity.Race
import org.springframework.stereotype.Component

@Component
class RaceRepository(
    private val raceJpaRepository: RaceJpaRepository,
) {
    fun saveRace(race: Race): Race = raceJpaRepository.save(race)
}
