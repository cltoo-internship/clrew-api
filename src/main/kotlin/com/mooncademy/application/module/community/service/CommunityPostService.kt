package com.mooncademy.application.module.community.service

import com.mooncademy.application.module.auth.exception.AuthException
import com.mooncademy.application.module.community.dto.CommunityPostDetailResponse
import com.mooncademy.application.module.community.dto.CommunityPostFeedResponse
import com.mooncademy.application.module.community.dto.CommunityPostRequest
import com.mooncademy.application.module.community.dto.CommunityPostSummaryResponse
import com.mooncademy.application.module.community.dto.CreateCommunityPostResponse
import com.mooncademy.application.module.community.entity.CommunityPost
import com.mooncademy.application.module.community.entity.CommunityPostImage
import com.mooncademy.application.module.community.enums.CommunityPostFeedScope
import com.mooncademy.application.module.community.exception.CommunityException
import com.mooncademy.application.module.community.repository.CommunityPostCategoryRepository
import com.mooncademy.application.module.community.repository.CommunityPostImageRepository
import com.mooncademy.application.module.community.repository.CommunityPostRepository
import com.mooncademy.application.module.community.repository.CommunityRepository
import com.mooncademy.application.module.community.validator.CommunityPostValidator
import com.mooncademy.application.module.media.bo.MediaBo
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import java.time.LocalDateTime

@Service
class CommunityPostService(
    private val communityRepository: CommunityRepository,
    private val communityPostRepository: CommunityPostRepository,
    private val communityPostCategoryRepository: CommunityPostCategoryRepository,
    private val communityPostImageRepository: CommunityPostImageRepository,
    private val communityPostValidator: CommunityPostValidator,
    private val mediaBo: MediaBo,
) {
    @Transactional(readOnly = true)
    fun searchCommunityPosts(
        communityId: Long,
        communityPostCategoryId: Long?,
        keyword: String?,
        pageable: Pageable,
    ): Page<CommunityPostSummaryResponse> {
        communityRepository.validateActiveCommunity(communityId)
        return communityPostRepository.findActiveCommunityPostSummaries(
            communityId,
            communityPostCategoryId,
            keyword?.trim()?.takeIf { it.isNotEmpty() },
            pageable,
        )
    }

    /** 모든 대회의 글을 최신순으로. raceId 가 있으면 scope 와 상관없이 그 대회만, BOOKMARKED 는 로그인(memberId)이 필요하다. */
    @Transactional(readOnly = true)
    fun getCommunityPostFeeds(
        scope: CommunityPostFeedScope,
        raceId: Long?,
        categoryName: String?,
        memberId: Long?,
        pageable: Pageable,
    ): Page<CommunityPostFeedResponse> {
        val bookmarkedMemberId = if (raceId == null && scope == CommunityPostFeedScope.BOOKMARKED) {
            memberId ?: throw AuthException.UnauthorizedException()
        } else {
            null
        }
        return communityPostRepository.findActiveCommunityPostFeeds(
            raceId,
            bookmarkedMemberId,
            categoryName?.trim()?.takeIf { it.isNotEmpty() },
            pageable,
        )
    }

    /** 상세 조회마다 조회수를 1 올린다 (같은 사람의 재조회도 센다). */
    @Transactional
    fun getCommunityPostDetailAndIncreaseViewCount(communityId: Long, communityPostId: Long): CommunityPostDetailResponse {
        communityRepository.validateActiveCommunity(communityId)
        if (!communityPostRepository.increaseCommunityPostViewCount(communityId, communityPostId)) {
            throw CommunityException.CommunityPostNotFoundException()
        }

        val communityPostDetail = communityPostRepository.findActiveCommunityPostDetail(communityId, communityPostId)
            ?: throw CommunityException.CommunityPostNotFoundException()
        val imageUrls = communityPostImageRepository.findActiveStorageKeys(communityPostId).map(mediaBo::createAccessUrl)
        return communityPostDetail.copy(imageUrls = imageUrls)
    }

    @Transactional
    fun createCommunityPost(
        communityId: Long,
        memberId: Long,
        request: CommunityPostRequest,
        images: List<MultipartFile>,
    ): CreateCommunityPostResponse {
        communityRepository.validateActiveCommunity(communityId)
        val communityPostCategory =
            communityPostCategoryRepository.findActiveCommunityPostCategory(communityId, request.communityPostCategoryId)
        communityPostValidator.validateReviewPost(communityId, communityPostCategory, images.size)
        communityPostValidator.validateImages(images)

        val communityPostId = communityPostRepository.saveCommunityPost(
            CommunityPost(
                communityId = communityId,
                memberId = memberId,
                communityPostCategoryId = communityPostCategory.id,
                title = request.title.trim(),
                content = request.content.trim(),
            ),
        ).id!!

        communityPostImageRepository.saveCommunityPostImages(
            images.mapIndexed { index, image ->
                CommunityPostImage(
                    communityPostId = communityPostId,
                    mediaId = mediaBo.uploadMedia(memberId, image),
                    sortOrder = index,
                )
            },
        )
        return CreateCommunityPostResponse(communityPostId = communityPostId)
    }

    @Transactional
    fun updateCommunityPost(communityId: Long, communityPostId: Long, memberId: Long, request: CommunityPostRequest) {
        val communityPost = communityPostRepository.findActiveCommunityPostWrittenByMember(communityId, communityPostId, memberId)
            ?: throw CommunityException.CommunityPostNotFoundException()
        val communityPostCategory =
            communityPostCategoryRepository.findActiveCommunityPostCategory(communityId, request.communityPostCategoryId)
        communityPostValidator.validateReviewPost(
            communityId,
            communityPostCategory,
            communityPostImageRepository.countCommunityPostImages(communityPostId),
        )

        communityPost.communityPostCategoryId = communityPostCategory.id
        communityPost.title = request.title.trim()
        communityPost.content = request.content.trim()
    }

    @Transactional
    fun deleteCommunityPost(communityId: Long, communityPostId: Long, memberId: Long) {
        val communityPost = communityPostRepository.findActiveCommunityPostWrittenByMember(communityId, communityPostId, memberId)
            ?: throw CommunityException.CommunityPostNotFoundException()
        communityPost.deletedAt = LocalDateTime.now()
    }

    @Transactional
    fun deleteCommunityPostByAdmin(communityId: Long, communityPostId: Long) {
        val communityPost = communityPostRepository.findActiveCommunityPost(communityId, communityPostId)
            ?: throw CommunityException.CommunityPostNotFoundException()
        communityPost.deletedAt = LocalDateTime.now()
    }
}
