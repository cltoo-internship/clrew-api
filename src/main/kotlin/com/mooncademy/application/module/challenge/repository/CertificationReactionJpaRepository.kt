package com.mooncademy.application.module.challenge.repository

import com.mooncademy.application.module.challenge.entity.CertificationReaction
import com.mooncademy.application.module.challenge.enums.CheerEmoji
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDateTime

interface CertificationReactionJpaRepository : JpaRepository<CertificationReaction, Long> {
    fun findAllByMemberIdAndCertificationIdIn(
        memberId: Long,
        certificationIds: List<Long>,
    ): List<CertificationReaction>

    @Modifying(flushAutomatically = true)
    @Query(
        nativeQuery = true,
        value = """
            INSERT INTO certification_reaction (certification_id, member_id, emoji, created_at, updated_at)
            VALUES (:certificationId, :memberId, :emoji, :createdAt, :createdAt)
            ON CONFLICT (certification_id, member_id, emoji) DO NOTHING
        """,
    )
    fun insertReactionIgnoringDuplicate(
        @Param("certificationId") certificationId: Long,
        @Param("memberId") memberId: Long,
        @Param("emoji") emoji: String,
        @Param("createdAt") createdAt: LocalDateTime,
    ): Int

    @Modifying
    @Query(
        """
            DELETE FROM CertificationReaction cr
            WHERE cr.certificationId = :certificationId AND cr.memberId = :memberId AND cr.emoji = :emoji
        """,
    )
    fun deleteReaction(
        @Param("certificationId") certificationId: Long,
        @Param("memberId") memberId: Long,
        @Param("emoji") emoji: CheerEmoji,
    ): Int
}
