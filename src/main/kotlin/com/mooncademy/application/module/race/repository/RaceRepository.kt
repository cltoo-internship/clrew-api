package com.mooncademy.application.module.race.repository

import com.mooncademy.application.module.race.dto.RaceChallengeInfo
import com.mooncademy.application.module.race.dto.RaceDetailResponse
import com.mooncademy.application.module.race.dto.RaceSummaryResponse
import com.mooncademy.application.module.race.entity.Race
import com.mooncademy.application.module.race.enums.RaceSort
import com.mooncademy.application.module.race.enums.RaceSource
import com.mooncademy.application.module.race.exception.RaceException
import com.mooncademy.application.module.race.repositoryimpl.RaceRepositorySupport
import com.mooncademy.application.util.violatedConstraintName
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Component
import java.time.LocalDate

@Component
class RaceRepository(
    private val raceJpaRepository: RaceJpaRepository,
    private val raceRepositorySupport: RaceRepositorySupport,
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

    fun findUpcomingRaceSummaries(
        keyword: String?,
        today: LocalDate,
        sort: RaceSort,
        openOnly: Boolean,
        pageable: Pageable,
    ): Page<RaceSummaryResponse> =
        raceRepositorySupport.findUpcomingRaceSummaries(keyword, today, sort, openOnly, pageable)

    fun findAllUpcomingRaceSummaries(
        keyword: String?,
        today: LocalDate,
        sort: RaceSort,
        openOnly: Boolean,
    ): List<RaceSummaryResponse> =
        raceRepositorySupport.findAllUpcomingRaceSummaries(keyword, today, sort, openOnly)

    fun findActiveRace(raceId: Long): Race? = raceJpaRepository.findByIdAndDeletedAtIsNull(raceId)

    fun findRaceSummaries(keyword: String?, pageable: Pageable): Page<RaceSummaryResponse> =
        raceRepositorySupport.findRaceSummaries(keyword, pageable)

    fun findActiveRaceDetail(raceId: Long): RaceDetailResponse? = raceRepositorySupport.findActiveRaceDetail(raceId)

    fun findRecentCertifiedMemberIds(raceId: Long, limit: Long): List<Long> =
        raceRepositorySupport.findRecentCertifiedMemberIds(raceId, limit)

    fun findActiveRaceChallengeInfos(raceIds: List<Long>): List<RaceChallengeInfo> =
        raceRepositorySupport.findActiveRaceChallengeInfos(raceIds)

    fun findUpcomingRaceChallengeInfos(today: LocalDate): List<RaceChallengeInfo> =
        raceRepositorySupport.findUpcomingRaceChallengeInfos(today)

    fun findRaceChallengeInfoIncludingDeleted(raceId: Long): RaceChallengeInfo? =
        raceRepositorySupport.findRaceChallengeInfoIncludingDeleted(raceId)

    fun findRaceChallengeInfosStartingBetween(fromDate: LocalDate, toDate: LocalDate): List<RaceChallengeInfo> =
        raceRepositorySupport.findRaceChallengeInfosStartingBetween(fromDate, toDate)

    fun countActiveRacesByIds(raceIds: Collection<Long>): Long = raceRepositorySupport.countActiveRacesByIds(raceIds)
}
