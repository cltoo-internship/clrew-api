package com.mooncademy.application.module.race.service

import com.mooncademy.application.module.community.bo.CommunityBo
import com.mooncademy.application.module.race.dto.RaceDetailResponse
import com.mooncademy.application.module.race.dto.RaceSummaryResponse
import com.mooncademy.application.module.race.dto.RaceUpdateRequest
import com.mooncademy.application.module.race.entity.Race
import com.mooncademy.application.module.race.exception.RaceException
import com.mooncademy.application.module.race.repository.RaceRepository
import com.mooncademy.application.util.DateTimeUtils
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.LocalDateTime

@Service
class RaceService(
    private val raceRepository: RaceRepository,
    private val communityBo: CommunityBo,
) {
    @Transactional(readOnly = true)
    fun getUpcomingRaces(keyword: String?, pageable: Pageable): Page<RaceSummaryResponse> =
        raceRepository.findUpcomingRaceSummaries(
            keyword?.trim()?.takeIf { it.isNotEmpty() },
            LocalDate.now(DateTimeUtils.SEOUL_ZONE),
            pageable,
        )

    @Transactional(readOnly = true)
    fun getRaceDetail(raceId: Long): RaceDetailResponse =
        raceRepository.findActiveRaceDetail(raceId) ?: throw RaceException.RaceNotFoundException()

    @Transactional(readOnly = true)
    fun getRacesForAdmin(keyword: String?, pageable: Pageable): Page<RaceSummaryResponse> =
        raceRepository.findRaceSummaries(keyword?.trim()?.takeIf { it.isNotEmpty() }, pageable)

    @Transactional
    fun updateRace(raceId: Long, request: RaceUpdateRequest) {
        val race = raceRepository.findActiveRace(raceId) ?: throw RaceException.RaceNotFoundException()
        race.updateByAdmin(request, LocalDateTime.now(DateTimeUtils.SEOUL_ZONE))
    }

    @Transactional
    fun upsertRace(fetchedRace: Race) {
        val existingRace = raceRepository.findRaceBySourceAndSourceId(
            checkNotNull(fetchedRace.source),
            checkNotNull(fetchedRace.sourceId),
        )

        if (existingRace == null) {
            val raceId = raceRepository.saveRace(fetchedRace).id!!
            communityBo.createCommunity(raceId)
        } else if (existingRace.adminEditedAt == null) {
            existingRace.overwriteWith(fetchedRace)
        }
    }
}
