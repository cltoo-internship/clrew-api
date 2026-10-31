package com.mooncademy.application.module.community.repository

import com.mooncademy.application.module.community.dto.CommunityCommentResponse
import com.mooncademy.application.module.community.entity.CommunityComment
import com.mooncademy.application.module.community.repositoryimpl.CommunityCommentRepositorySupport
import org.springframework.stereotype.Component

@Component
class CommunityCommentRepository(
    private val communityCommentJpaRepository: CommunityCommentJpaRepository,
    private val communityCommentRepositorySupport: CommunityCommentRepositorySupport,
) {
    fun saveCommunityComment(communityComment: CommunityComment): CommunityComment =
        communityCommentJpaRepository.save(communityComment)

    /** 본인이 쓴 댓글만 찾는다. 다른 사람 댓글이면 없는 댓글과 똑같이 null 이다. */
    fun findActiveCommunityCommentWrittenByMember(
        communityPostId: Long,
        communityCommentId: Long,
        memberId: Long,
    ): CommunityComment? =
        communityCommentJpaRepository.findByIdAndCommunityPostIdAndMemberIdAndDeletedAtIsNull(
            communityCommentId,
            communityPostId,
            memberId,
        )

    fun findActiveCommunityComments(communityPostId: Long): List<CommunityCommentResponse> =
        communityCommentRepositorySupport.findActiveCommunityCommentsByCommunityPostId(communityPostId)
}
