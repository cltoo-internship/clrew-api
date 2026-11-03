package com.mooncademy.application.module.race.repository

import com.mooncademy.application.module.race.entity.RaceInterest
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDateTime

interface RaceInterestJpaRepository : JpaRepository<RaceInterest, Long> {
    @Modifying(flushAutomatically = true)
    @Query(
        nativeQuery = true,
        value = """
            INSERT INTO race_interest (member_id, race_id, created_at, updated_at)
            VALUES (:memberId, :raceId, :createdAt, :createdAt)
            ON CONFLICT (member_id, race_id) DO NOTHING
        """,
    )
    fun insertRaceInterestIgnoringDuplicate(
        @Param("memberId") memberId: Long,
        @Param("raceId") raceId: Long,
        @Param("createdAt") createdAt: LocalDateTime,
    ): Int
}
