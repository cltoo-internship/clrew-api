package com.mooncademy.application.module.community.repositoryimpl

import com.mooncademy.application.module.community.dto.CommunityPostCategoryResponse
import com.mooncademy.application.module.community.dto.QCommunityPostCategoryResponse
import com.mooncademy.application.module.community.entity.QCommunityPostCategory.communityPostCategory
import com.querydsl.jpa.impl.JPAQueryFactory
import org.springframework.stereotype.Component

@Component
class CommunityPostCategoryRepositorySupport(
    private val queryFactory: JPAQueryFactory,
) {
    fun findActiveCommunityPostCategoriesByCommunityId(communityId: Long): List<CommunityPostCategoryResponse> =
        queryFactory
            .select(
                QCommunityPostCategoryResponse(
                    communityPostCategory.id,
                    communityPostCategory.name,
                    communityPostCategory.afterRaceOnly,
                ),
            )
            .from(communityPostCategory)
            .where(communityPostCategory.communityId.eq(communityId), communityPostCategory.deletedAt.isNull)
            .orderBy(communityPostCategory.id.asc())
            .fetch()
}
