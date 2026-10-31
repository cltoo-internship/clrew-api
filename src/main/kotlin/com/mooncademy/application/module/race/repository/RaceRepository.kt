package com.mooncademy.application.module.race.repository

import com.mooncademy.application.module.race.entity.Race
import com.mooncademy.application.module.race.enums.RaceSource
import com.mooncademy.application.module.race.exception.RaceException
import com.mooncademy.application.util.violatedConstraintName
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Component

@Component
class RaceRepository(
    private val raceJpaRepository: RaceJpaRepository,
) {
    fun saveRace(race: Race): Race =
        try {
            raceJpaRepository.saveAndFlush(race)
        } catch (e: DataIntegrityViolationException) {
            throw when (e.violatedConstraintName()) {
                Race.UQ_RACE_SOURCE_SOURCE_ID -> RaceException.RaceDuplicatedSourceException(cause = e)
                else -> e
            }
        }

    fun findRaceBySourceAndSourceId(source: RaceSource, sourceId: Long): Race? =
        raceJpaRepository.findBySourceAndSourceId(source, sourceId)
}
