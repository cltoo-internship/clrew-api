package com.mooncademy.application.module.community.dto

import com.querydsl.core.annotations.QueryProjection
import java.time.LocalDateTime

data class CommunityPostDetailResponse @QueryProjection constructor(
    val id: Long,
    val communityId: Long,
    val communityPostCategoryId: Long?,
    val communityPostCategoryName: String?,
    val title: String,
    val content: String,
    val memberId: Long,
    val memberName: String?,
    val viewCount: Long,
    val commentCount: Long,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime?,
)
