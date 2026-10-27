package com.mooncademy.application.module.community.service

import com.mooncademy.application.module.community.dto.CommunityPostDetailResponse
import com.mooncademy.application.module.community.dto.CommunityPostRequest
import com.mooncademy.application.module.community.dto.CommunityPostSummaryResponse
import com.mooncademy.application.module.community.dto.CreateCommunityPostResponse
import com.mooncademy.application.module.community.entity.CommunityPost
import com.mooncademy.application.module.community.exception.CommunityException
import com.mooncademy.application.module.community.repository.CommunityMemberRepository
import com.mooncademy.application.module.community.repository.CommunityPostCategoryRepository
import com.mooncademy.application.module.community.repository.CommunityPostRepository
import com.mooncademy.application.module.community.repository.CommunityRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class CommunityPostService(
    private val communityRepository: CommunityRepository,
    private val communityMemberRepository: CommunityMemberRepository,
    private val communityPostRepository: CommunityPostRepository,
    private val communityPostCategoryRepository: CommunityPostCategoryRepository,
) {
    @Transactional(readOnly = true)
    fun getCommunityPosts(
        communityId: Long,
        communityPostCategoryId: Long?,
        pageable: Pageable,
    ): Page<CommunityPostSummaryResponse> {
        communityRepository.validateActiveCommunity(communityId)
        return communityPostRepository.findActiveCommunityPostSummaries(communityId, communityPostCategoryId, pageable)
    }

    /** 상세 조회마다 조회수를 1 올린다 (같은 사람의 재조회도 센다). */
    @Transactional
    fun getCommunityPost(communityId: Long, communityPostId: Long): CommunityPostDetailResponse {
        communityRepository.validateActiveCommunity(communityId)
        if (!communityPostRepository.increaseCommunityPostViewCount(communityId, communityPostId)) {
            throw CommunityException.CommunityPostNotFoundException()
        }

        return communityPostRepository.findActiveCommunityPostDetail(communityId, communityPostId)
            ?: throw CommunityException.CommunityPostNotFoundException()
    }

    @Transactional
    fun createCommunityPost(communityId: Long, memberId: Long, request: CommunityPostRequest): CreateCommunityPostResponse {
        communityMemberRepository.validateCommunityMember(communityId, memberId)
        communityPostCategoryRepository.validateActiveCommunityPostCategory(communityId, request.communityPostCategoryId)

        val communityPost = communityPostRepository.saveCommunityPost(
            CommunityPost(
                communityId = communityId,
                memberId = memberId,
                communityPostCategoryId = request.communityPostCategoryId,
                title = request.title.trim(),
                content = request.content.trim(),
            ),
        )
        return CreateCommunityPostResponse(communityPostId = communityPost.id!!)
    }

    @Transactional
    fun updateCommunityPost(communityId: Long, communityPostId: Long, memberId: Long, request: CommunityPostRequest) {
        val communityPost = communityPostRepository.findActiveCommunityPostWrittenByMember(communityId, communityPostId, memberId)
            ?: throw CommunityException.CommunityPostNotFoundException()
        communityPostCategoryRepository.validateActiveCommunityPostCategory(communityId, request.communityPostCategoryId)
        communityPost.communityPostCategoryId = request.communityPostCategoryId
        communityPost.title = request.title.trim()
        communityPost.content = request.content.trim()
    }

    @Transactional
    fun deleteCommunityPost(communityId: Long, communityPostId: Long, memberId: Long) {
        val communityPost = communityPostRepository.findActiveCommunityPostWrittenByMember(communityId, communityPostId, memberId)
            ?: throw CommunityException.CommunityPostNotFoundException()
        communityPost.deletedAt = LocalDateTime.now()
    }
}
