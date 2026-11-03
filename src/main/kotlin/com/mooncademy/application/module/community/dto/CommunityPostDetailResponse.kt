package com.mooncademy.application.module.community.dto

import com.querydsl.core.annotations.QueryProjection
import java.time.LocalDateTime

data class CommunityPostDetailResponse(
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
    val imageUrls: List<String>,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime?,
) {
    @QueryProjection
    constructor(
        id: Long,
        communityId: Long,
        communityPostCategoryId: Long?,
        communityPostCategoryName: String?,
        title: String,
        content: String,
        memberId: Long,
        memberName: String?,
        viewCount: Long,
        commentCount: Long,
        createdAt: LocalDateTime,
        updatedAt: LocalDateTime?,
    ) : this(
        id = id,
        communityId = communityId,
        communityPostCategoryId = communityPostCategoryId,
        communityPostCategoryName = communityPostCategoryName,
        title = title,
        content = content,
        memberId = memberId,
        memberName = memberName,
        viewCount = viewCount,
        commentCount = commentCount,
        imageUrls = emptyList(),
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}
