package com.mooncademy.application.module.community.repository

import com.mooncademy.application.module.community.entity.CommunityPost
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface CommunityPostJpaRepository : JpaRepository<CommunityPost, Long> {
    fun findByIdAndCommunityIdAndMemberIdAndDeletedAtIsNull(id: Long, communityId: Long, memberId: Long): CommunityPost?

    fun findByIdAndCommunityIdAndDeletedAtIsNull(id: Long, communityId: Long): CommunityPost?

    // 조회 동시 요청에서 증가분이 유실되지 않도록 DB 에서 바로 +1 한다. 벌크 UPDATE 라 updated_at 은 바뀌지 않는다.
    @Modifying
    @Query(
        "update CommunityPost p set p.viewCount = p.viewCount + 1 " +
            "where p.id = :id and p.communityId = :communityId and p.deletedAt is null",
    )
    fun increaseViewCount(@Param("id") id: Long, @Param("communityId") communityId: Long): Int

    // 커뮤니티마다 최신 글 limit 개의 id. window 함수는 QueryDSL 로 쓸 수 없어 native 로 쓴다 (인덱스 community_id, id)
    @Query(
        nativeQuery = true,
        value = """
            SELECT latest.id
            FROM (
                SELECT p.id, ROW_NUMBER() OVER (PARTITION BY p.community_id ORDER BY p.id DESC) AS row_num
                FROM community_post p
                WHERE p.community_id IN (:communityIds) AND p.deleted_at IS NULL
            ) latest
            WHERE latest.row_num <= :limit
        """,
    )
    fun findLatestCommunityPostIds(
        @Param("communityIds") communityIds: List<Long>,
        @Param("limit") limit: Int,
    ): List<Long>
}
