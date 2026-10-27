package com.mooncademy.application.module.race.service

import com.mooncademy.application.module.community.bo.CommunityBo
import com.mooncademy.application.module.race.entity.Race
import com.mooncademy.application.module.race.repository.RaceRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class RaceService(
    private val raceRepository: RaceRepository,
    private val communityBo: CommunityBo,
) {
    @Transactional
    fun createRace(name: String, location: String, startAt: LocalDateTime): Long {
        val raceId = raceRepository.saveRace(Race(name = name.trim(), location = location.trim(), startAt = startAt)).id!!
        communityBo.createCommunity(raceId)
        return raceId
    }
}
