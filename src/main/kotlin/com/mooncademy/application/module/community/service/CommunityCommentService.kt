package com.mooncademy.application.module.community.service

import com.mooncademy.application.module.community.dto.CommunityCommentRequest
import com.mooncademy.application.module.community.dto.CommunityCommentResponse
import com.mooncademy.application.module.community.dto.CreateCommunityCommentResponse
import com.mooncademy.application.module.community.entity.CommunityComment
import com.mooncademy.application.module.community.exception.CommunityException
import com.mooncademy.application.module.community.repository.CommunityCommentRepository
import com.mooncademy.application.module.community.repository.CommunityPostRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class CommunityCommentService(
    private val communityPostRepository: CommunityPostRepository,
    private val communityCommentRepository: CommunityCommentRepository,
) {
    @Transactional(readOnly = true)
    fun getCommunityComments(communityId: Long, communityPostId: Long): List<CommunityCommentResponse> {
        communityPostRepository.validateActiveCommunityPost(communityId, communityPostId)
        return communityCommentRepository.findActiveCommunityComments(communityPostId)
    }

    @Transactional
    fun createCommunityComment(
        communityId: Long,
        communityPostId: Long,
        memberId: Long,
        request: CommunityCommentRequest,
    ): CreateCommunityCommentResponse {
        communityPostRepository.validateActiveCommunityPost(communityId, communityPostId)

        val communityComment = communityCommentRepository.saveCommunityComment(
            CommunityComment(communityPostId = communityPostId, memberId = memberId, content = request.content.trim()),
        )
        return CreateCommunityCommentResponse(communityCommentId = communityComment.id!!)
    }

    @Transactional
    fun deleteCommunityComment(communityId: Long, communityPostId: Long, communityCommentId: Long, memberId: Long) {
        communityPostRepository.validateActiveCommunityPost(communityId, communityPostId)

        val communityComment =
            communityCommentRepository.findActiveCommunityCommentWrittenByMember(communityPostId, communityCommentId, memberId)
                ?: throw CommunityException.CommunityCommentNotFoundException()
        communityComment.deletedAt = LocalDateTime.now()
    }

    @Transactional
    fun deleteCommunityCommentByAdmin(communityId: Long, communityPostId: Long, communityCommentId: Long) {
        communityPostRepository.validateActiveCommunityPost(communityId, communityPostId)

        val communityComment = communityCommentRepository.findActiveCommunityComment(communityPostId, communityCommentId)
            ?: throw CommunityException.CommunityCommentNotFoundException()
        communityComment.deletedAt = LocalDateTime.now()
    }
}
