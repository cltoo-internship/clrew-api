package com.mooncademy.application.module.community.service

import com.mooncademy.application.module.community.dto.CommunityPostCategoryResponse
import com.mooncademy.application.module.community.dto.CommunityResponse
import com.mooncademy.application.module.community.exception.CommunityException
import com.mooncademy.application.module.community.repository.CommunityMemberRepository
import com.mooncademy.application.module.community.repository.CommunityPostCategoryRepository
import com.mooncademy.application.module.community.repository.CommunityRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CommunityService(
    private val communityRepository: CommunityRepository,
    private val communityMemberRepository: CommunityMemberRepository,
    private val communityPostCategoryRepository: CommunityPostCategoryRepository,
) {
    @Transactional(readOnly = true)
    fun getCommunityByRaceId(raceId: Long): CommunityResponse =
        communityRepository.findActiveCommunityByRaceId(raceId) ?: throw CommunityException.CommunityNotFoundException()

    @Transactional(readOnly = true)
    fun getCommunityPostCategories(communityId: Long): List<CommunityPostCategoryResponse> {
        communityRepository.validateActiveCommunity(communityId)
        return communityPostCategoryRepository.findActiveCommunityPostCategories(communityId)
    }

    /** 이미 참여 중이면 그대로 성공 처리한다. */
    @Transactional
    fun joinCommunity(communityId: Long, memberId: Long) {
        communityRepository.validateActiveCommunity(communityId)
        communityMemberRepository.saveCommunityMemberIgnoringDuplicate(communityId, memberId)
    }

    /** 참여 중이 아니어도 그대로 성공 처리한다. 작성한 게시글·댓글은 남는다. */
    @Transactional
    fun leaveCommunity(communityId: Long, memberId: Long) {
        communityRepository.validateActiveCommunity(communityId)
        communityMemberRepository.deleteCommunityMember(communityId, memberId)
    }
}
