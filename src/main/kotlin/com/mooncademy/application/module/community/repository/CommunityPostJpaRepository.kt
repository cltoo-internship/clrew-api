package com.mooncademy.application.module.community.repository

import com.mooncademy.application.module.community.entity.CommunityPost
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface CommunityPostJpaRepository : JpaRepository<CommunityPost, Long> {
    fun findByIdAndCommunityIdAndMemberIdAndDeletedAtIsNull(id: Long, communityId: Long, memberId: Long): CommunityPost?

    // 조회 동시 요청에서 증가분이 유실되지 않도록 DB 에서 바로 +1 한다. 벌크 UPDATE 라 updated_at 은 바뀌지 않는다.
    @Modifying
    @Query(
        "update CommunityPost p set p.viewCount = p.viewCount + 1 " +
            "where p.id = :id and p.communityId = :communityId and p.deletedAt is null",
    )
    fun increaseViewCount(@Param("id") id: Long, @Param("communityId") communityId: Long): Int
}
