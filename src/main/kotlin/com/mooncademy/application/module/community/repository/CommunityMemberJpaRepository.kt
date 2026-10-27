package com.mooncademy.application.module.community.repository

import com.mooncademy.application.module.community.entity.CommunityMember
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDateTime

interface CommunityMemberJpaRepository : JpaRepository<CommunityMember, Long> {
    @Modifying(flushAutomatically = true)
    @Query(
        nativeQuery = true,
        value = """
            INSERT INTO community_member (community_id, member_id, created_at, updated_at)
            VALUES (:communityId, :memberId, :createdAt, :createdAt)
            ON CONFLICT (community_id, member_id) DO NOTHING
        """,
    )
    fun insertCommunityMemberIgnoringDuplicate(
        @Param("communityId") communityId: Long,
        @Param("memberId") memberId: Long,
        @Param("createdAt") createdAt: LocalDateTime,
    ): Int

    @Modifying
    @Query("delete from CommunityMember cm where cm.communityId = :communityId and cm.memberId = :memberId")
    fun deleteCommunityMember(@Param("communityId") communityId: Long, @Param("memberId") memberId: Long): Int
}
