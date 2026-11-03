package com.mooncademy.application.module.community.repository

import com.mooncademy.application.module.community.entity.CommunityPostCategory
import org.springframework.data.jpa.repository.JpaRepository

interface CommunityPostCategoryJpaRepository : JpaRepository<CommunityPostCategory, Long> {
    fun findByIdAndCommunityIdAndDeletedAtIsNull(id: Long, communityId: Long): CommunityPostCategory?
}
