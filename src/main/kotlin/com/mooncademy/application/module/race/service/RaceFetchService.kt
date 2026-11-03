package com.mooncademy.application.module.race.service

import com.mooncademy.application.config.response.error.DirectLogger
import com.mooncademy.application.module.race.bo.RaceProvider
import com.mooncademy.application.module.race.dto.RaceFetchResponse
import com.mooncademy.application.module.race.exception.RaceException
import org.springframework.stereotype.Service
import java.util.concurrent.atomic.AtomicBoolean

@Service
class RaceFetchService(
    private val raceProviders: List<RaceProvider>,
    private val raceService: RaceService,
) {
    private val fetching = AtomicBoolean(false)

    fun fetchAndSaveRaces(): RaceFetchResponse {
        if (!fetching.compareAndSet(false, true)) throw RaceException.RaceFetchAlreadyRunningException()

        try {
            return raceProviders.fold(RaceFetchResponse()) { total, provider -> total + fetchAndSaveRacesFrom(provider) }
        } finally {
            fetching.set(false)
        }
    }

    private fun fetchAndSaveRacesFrom(raceProvider: RaceProvider): RaceFetchResponse {
        val fetchedRaces = raceProvider.fetchRaces()
        val failedCount =
            fetchedRaces.count { fetchedRace ->
                runCatching { raceService.upsertRace(fetchedRace) }
                    .onFailure {
                        DirectLogger.logNonThrowingError(
                            "대회 가져오기 저장 실패. source=${fetchedRace.source}, sourceId=${fetchedRace.sourceId}",
                            it,
                        )
                    }
                    .isFailure
            }
        return RaceFetchResponse(fetchedCount = fetchedRaces.size, failedCount = failedCount)
    }
}
