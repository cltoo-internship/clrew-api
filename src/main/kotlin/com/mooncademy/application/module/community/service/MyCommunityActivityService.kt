package com.mooncademy.application.module.community.service

import com.mooncademy.application.module.community.dto.MyCommentedPostResponse
import com.mooncademy.application.module.community.dto.MyCommunityActivityResponse
import com.mooncademy.application.module.community.dto.MyCommunityPostResponse
import com.mooncademy.application.module.community.repository.CommunityPostRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class MyCommunityActivityService(
    private val communityPostRepository: CommunityPostRepository,
) {
    @Transactional(readOnly = true)
    fun getMyCommunityActivity(memberId: Long): MyCommunityActivityResponse =
        MyCommunityActivityResponse(
            postCount = communityPostRepository.countMyActiveCommunityPosts(memberId),
            commentedPostCount = communityPostRepository.countMyActiveCommentedCommunityPosts(memberId),
        )

    @Transactional(readOnly = true)
    fun getMyCommunityPosts(memberId: Long, pageable: Pageable): Page<MyCommunityPostResponse> =
        communityPostRepository.findMyActiveCommunityPosts(memberId, pageable)

    @Transactional(readOnly = true)
    fun getMyCommentedCommunityPosts(memberId: Long, pageable: Pageable): Page<MyCommentedPostResponse> =
        communityPostRepository.findMyActiveCommentedCommunityPosts(memberId, pageable)
}
