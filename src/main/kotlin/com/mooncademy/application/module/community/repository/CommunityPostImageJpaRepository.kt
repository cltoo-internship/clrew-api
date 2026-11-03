package com.mooncademy.application.module.community.repository

import com.mooncademy.application.module.community.entity.CommunityPostImage
import org.springframework.data.jpa.repository.JpaRepository

interface CommunityPostImageJpaRepository : JpaRepository<CommunityPostImage, Long> {
    fun countByCommunityPostId(communityPostId: Long): Long
}
