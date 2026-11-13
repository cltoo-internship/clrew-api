package com.mooncademy.application.module.community.repository

import com.mooncademy.application.module.community.entity.CommunityComment
import org.springframework.data.jpa.repository.JpaRepository

interface CommunityCommentJpaRepository : JpaRepository<CommunityComment, Long> {
    fun findByIdAndCommunityPostIdAndMemberIdAndDeletedAtIsNull(
        id: Long,
        communityPostId: Long,
        memberId: Long,
    ): CommunityComment?

    fun findByIdAndCommunityPostIdAndDeletedAtIsNull(id: Long, communityPostId: Long): CommunityComment?
}
