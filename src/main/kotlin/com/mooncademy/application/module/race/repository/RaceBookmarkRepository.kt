package com.mooncademy.application.module.race.repository

import com.mooncademy.application.module.race.dto.MyBookmarkedRaceResponse
import com.mooncademy.application.module.race.repositoryimpl.RaceBookmarkRepositorySupport
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.time.LocalDateTime

@Component
class RaceBookmarkRepository(
    private val raceBookmarkJpaRepository: RaceBookmarkJpaRepository,
    private val raceBookmarkRepositorySupport: RaceBookmarkRepositorySupport,
) {
    fun saveRaceBookmarkIgnoringDuplicate(memberId: Long, raceId: Long) {
        raceBookmarkJpaRepository.insertRaceBookmarkIgnoringDuplicate(memberId, raceId, LocalDateTime.now())
    }

    fun deleteRaceBookmarkOfMember(memberId: Long, raceId: Long) {
        raceBookmarkJpaRepository.deleteRaceBookmarkOfMember(memberId, raceId)
    }

    fun findBookmarkedRacesOfMember(memberId: Long, today: LocalDate): List<MyBookmarkedRaceResponse> =
        raceBookmarkRepositorySupport.findBookmarkedRacesOfMember(memberId, today)

    fun existsRaceBookmarkOfMember(memberId: Long, raceId: Long): Boolean =
        raceBookmarkJpaRepository.existsByMemberIdAndRaceId(memberId, raceId)
}
