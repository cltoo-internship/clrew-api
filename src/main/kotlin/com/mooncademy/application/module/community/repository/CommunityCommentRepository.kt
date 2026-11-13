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

    /** 작성자와 상관없이 찾는다. 관리자 삭제용이다. */
    fun findActiveCommunityComment(communityPostId: Long, communityCommentId: Long): CommunityComment? =
        communityCommentJpaRepository.findByIdAndCommunityPostIdAndDeletedAtIsNull(communityCommentId, communityPostId)

    fun findActiveCommunityComments(communityPostId: Long): List<CommunityCommentResponse> =
        communityCommentRepositorySupport.findActiveCommunityCommentsByCommunityPostId(communityPostId)
}
