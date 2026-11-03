package com.mooncademy.application.module.community.repository

import com.mooncademy.application.module.community.dto.CommunityPostCategoryResponse
import com.mooncademy.application.module.community.entity.CommunityPostCategory
import com.mooncademy.application.module.community.exception.CommunityException
import com.mooncademy.application.module.community.repositoryimpl.CommunityPostCategoryRepositorySupport
import org.springframework.stereotype.Component

@Component
class CommunityPostCategoryRepository(
    private val communityPostCategoryJpaRepository: CommunityPostCategoryJpaRepository,
    private val communityPostCategoryRepositorySupport: CommunityPostCategoryRepositorySupport,
) {
    fun saveCommunityPostCategories(communityPostCategories: List<CommunityPostCategory>): List<CommunityPostCategory> =
        communityPostCategoryJpaRepository.saveAll(communityPostCategories)

    /** 그 커뮤니티의 삭제되지 않은 말머리만 찾아, 다른 커뮤니티 말머리 id 를 막는다. */
    fun findActiveCommunityPostCategory(communityId: Long, communityPostCategoryId: Long): CommunityPostCategory =
        communityPostCategoryJpaRepository.findByIdAndCommunityIdAndDeletedAtIsNull(communityPostCategoryId, communityId)
            ?: throw CommunityException.CommunityPostCategoryNotFoundException()

    fun findActiveCommunityPostCategories(communityId: Long): List<CommunityPostCategoryResponse> =
        communityPostCategoryRepositorySupport.findActiveCommunityPostCategoriesByCommunityId(communityId)
}
