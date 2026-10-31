package com.mooncademy.application.module.race.service

import com.mooncademy.application.module.community.bo.CommunityBo
import com.mooncademy.application.module.race.entity.Race
import com.mooncademy.application.module.race.repository.RaceRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class RaceService(
    private val raceRepository: RaceRepository,
    private val communityBo: CommunityBo,
) {
    @Transactional
    fun upsertRace(fetchedRace: Race) {
        val existingRace =
            raceRepository.findRaceBySourceAndSourceId(checkNotNull(fetchedRace.source), checkNotNull(fetchedRace.sourceId))

        if (existingRace == null) createRace(fetchedRace) else existingRace.overwriteWith(fetchedRace)
    }

    private fun createRace(race: Race) {
        val raceId = raceRepository.saveRace(race).id!!
        communityBo.createCommunity(raceId)
    }
}
