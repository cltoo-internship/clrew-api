package com.mooncademy.application.module.community.repositoryimpl

import com.mooncademy.application.module.community.entity.QCommunityPostImage.communityPostImage
import com.mooncademy.application.module.media.entity.QMedia.media
import com.querydsl.jpa.impl.JPAQueryFactory
import org.springframework.stereotype.Component

@Component
class CommunityPostImageRepositorySupport(
    private val queryFactory: JPAQueryFactory,
) {
    fun findActiveStorageKeysByCommunityPostId(communityPostId: Long): List<String> =
        queryFactory
            .select(media.storageKey)
            .from(communityPostImage)
            .join(media).on(media.id.eq(communityPostImage.mediaId))
            .where(communityPostImage.communityPostId.eq(communityPostId), media.deletedAt.isNull)
            .orderBy(communityPostImage.sortOrder.asc())
            .fetch()
}
