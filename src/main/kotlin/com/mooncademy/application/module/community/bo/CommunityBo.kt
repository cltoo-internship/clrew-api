package com.mooncademy.application.module.community.bo

import com.mooncademy.application.module.community.entity.Community
import com.mooncademy.application.module.community.entity.CommunityPostCategory
import com.mooncademy.application.module.community.repository.CommunityPostCategoryRepository
import com.mooncademy.application.module.community.repository.CommunityRepository
import org.springframework.stereotype.Component

@Component
class CommunityBo(
    private val communityRepository: CommunityRepository,
    private val communityPostCategoryRepository: CommunityPostCategoryRepository,
) {
    fun createCommunity(raceId: Long): Long {
        val communityId = communityRepository.saveCommunity(Community(raceId = raceId)).id!!
        communityPostCategoryRepository.saveCommunityPostCategories(
            DEFAULT_COMMUNITY_POST_CATEGORY_NAMES.map { CommunityPostCategory(communityId = communityId, name = it) },
        )
        return communityId
    }

    companion object {
        val DEFAULT_COMMUNITY_POST_CATEGORY_NAMES = listOf("대회 정보", "준비·교통", "후기", "잡담")
    }
}
