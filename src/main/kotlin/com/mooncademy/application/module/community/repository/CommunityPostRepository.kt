package com.mooncademy.application.module.community.repository

import com.mooncademy.application.module.community.dto.CommunityPostDetailResponse
import com.mooncademy.application.module.community.dto.CommunityPostFeedResponse
import com.mooncademy.application.module.community.dto.CommunityPostSummaryResponse
import com.mooncademy.application.module.community.dto.LatestCommunityPostResponse
import com.mooncademy.application.module.community.dto.MyCommentedPostResponse
import com.mooncademy.application.module.community.dto.MyCommunityPostResponse
import com.mooncademy.application.module.community.entity.CommunityPost
import com.mooncademy.application.module.community.exception.CommunityException
import com.mooncademy.application.module.community.repositoryimpl.CommunityPostRepositorySupport
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Component

@Component
class CommunityPostRepository(
    private val communityPostJpaRepository: CommunityPostJpaRepository,
    private val communityPostRepositorySupport: CommunityPostRepositorySupport,
) {
    fun saveCommunityPost(communityPost: CommunityPost): CommunityPost = communityPostJpaRepository.save(communityPost)

    /** 커뮤니티가 삭제된 경우도 게시글 404 로 응답한다. */
    fun validateActiveCommunityPost(communityId: Long, communityPostId: Long) {
        if (!communityPostRepositorySupport.existsActiveCommunityPostInActiveCommunity(communityId, communityPostId)) {
            throw CommunityException.CommunityPostNotFoundException()
        }
    }

    /** 본인이 쓴 글만 찾는다. 다른 사람 글이면 없는 글과 똑같이 null 이라 글의 존재를 드러내지 않는다. */
    fun findActiveCommunityPostWrittenByMember(communityId: Long, communityPostId: Long, memberId: Long): CommunityPost? =
        communityPostJpaRepository.findByIdAndCommunityIdAndMemberIdAndDeletedAtIsNull(communityPostId, communityId, memberId)

    /** 작성자와 상관없이 찾는다. 관리자 삭제용이다. */
    fun findActiveCommunityPost(communityId: Long, communityPostId: Long): CommunityPost? =
        communityPostJpaRepository.findByIdAndCommunityIdAndDeletedAtIsNull(communityPostId, communityId)

    /** 증가시킨 row 가 없으면(없는 글·삭제된 글·다른 커뮤니티 글) false */
    fun increaseCommunityPostViewCount(communityId: Long, communityPostId: Long): Boolean =
        communityPostJpaRepository.increaseViewCount(communityPostId, communityId) > 0

    fun findActiveCommunityPostSummaries(
        communityId: Long,
        communityPostCategoryId: Long?,
        keyword: String?,
        pageable: Pageable,
    ): Page<CommunityPostSummaryResponse> =
        communityPostRepositorySupport.findActiveCommunityPostSummaries(communityId, communityPostCategoryId, keyword, pageable)

    fun findActiveCommunityPostFeeds(
        raceId: Long?,
        bookmarkedMemberId: Long?,
        categoryName: String?,
        pageable: Pageable,
    ): Page<CommunityPostFeedResponse> =
        communityPostRepositorySupport.findActiveCommunityPostFeeds(raceId, bookmarkedMemberId, categoryName, pageable)

    fun findActiveCommunityPostDetail(communityId: Long, communityPostId: Long): CommunityPostDetailResponse? =
        communityPostRepositorySupport.findActiveCommunityPostDetail(communityId, communityPostId)

    fun countMyActiveCommunityPosts(memberId: Long): Long =
        communityPostRepositorySupport.countMyActiveCommunityPosts(memberId)

    fun countMyActiveCommentedCommunityPosts(memberId: Long): Long =
        communityPostRepositorySupport.countMyActiveCommentedCommunityPosts(memberId)

    fun findMyActiveCommunityPosts(memberId: Long, pageable: Pageable): Page<MyCommunityPostResponse> =
        communityPostRepositorySupport.findMyActiveCommunityPosts(memberId, pageable)

    fun findMyActiveCommentedCommunityPosts(memberId: Long, pageable: Pageable): Page<MyCommentedPostResponse> =
        communityPostRepositorySupport.findMyActiveCommentedCommunityPosts(memberId, pageable)

    /** 커뮤니티마다 최신 글 limit 개를 최신순으로. IN 절에 빈 목록이 들어가지 않도록 먼저 return 한다. */
    fun findLatestCommunityPosts(communityIds: List<Long>, limit: Int): List<LatestCommunityPostResponse> {
        if (communityIds.isEmpty()) {
            return emptyList()
        }
        val communityPostIds = communityPostJpaRepository.findLatestCommunityPostIds(communityIds, limit)
        if (communityPostIds.isEmpty()) {
            return emptyList()
        }
        return communityPostRepositorySupport.findLatestCommunityPosts(communityPostIds)
    }
}
