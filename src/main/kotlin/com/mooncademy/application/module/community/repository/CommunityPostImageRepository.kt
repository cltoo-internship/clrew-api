package com.mooncademy.application.module.community.repository

import com.mooncademy.application.module.community.entity.CommunityPostImage
import com.mooncademy.application.module.community.repositoryimpl.CommunityPostImageRepositorySupport
import org.springframework.stereotype.Component

@Component
class CommunityPostImageRepository(
    private val communityPostImageJpaRepository: CommunityPostImageJpaRepository,
    private val communityPostImageRepositorySupport: CommunityPostImageRepositorySupport,
) {
    fun saveCommunityPostImages(communityPostImages: List<CommunityPostImage>): List<CommunityPostImage> =
        communityPostImageJpaRepository.saveAll(communityPostImages)

    fun countCommunityPostImages(communityPostId: Long): Int =
        communityPostImageJpaRepository.countByCommunityPostId(communityPostId).toInt()

    fun findActiveStorageKeys(communityPostId: Long): List<String> =
        communityPostImageRepositorySupport.findActiveStorageKeysByCommunityPostId(communityPostId)
}
