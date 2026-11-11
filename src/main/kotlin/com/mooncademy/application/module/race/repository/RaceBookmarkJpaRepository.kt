package com.mooncademy.application.module.race.repository

import com.mooncademy.application.module.race.entity.RaceBookmark
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDateTime

interface RaceBookmarkJpaRepository : JpaRepository<RaceBookmark, Long> {
    @Modifying(flushAutomatically = true)
    @Query(
        nativeQuery = true,
        value = """
            INSERT INTO race_bookmark (member_id, race_id, created_at, updated_at)
            VALUES (:memberId, :raceId, :createdAt, :createdAt)
            ON CONFLICT (member_id, race_id) DO NOTHING
        """,
    )
    fun insertRaceBookmarkIgnoringDuplicate(
        @Param("memberId") memberId: Long,
        @Param("raceId") raceId: Long,
        @Param("createdAt") createdAt: LocalDateTime,
    ): Int

    @Modifying
    @Query("delete from RaceBookmark rb where rb.memberId = :memberId and rb.raceId = :raceId")
    fun deleteRaceBookmarkOfMember(@Param("memberId") memberId: Long, @Param("raceId") raceId: Long): Int

    fun existsByMemberIdAndRaceId(memberId: Long, raceId: Long): Boolean
}
