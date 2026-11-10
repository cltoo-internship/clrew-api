package com.mooncademy.application.module.community.dto

import com.querydsl.core.annotations.QueryProjection
import java.time.LocalDateTime

data class CommunityPostFeedResponse @QueryProjection constructor(
    val id: Long,
    val raceId: Long,
    val raceName: String,
    val raceStartAt: LocalDateTime,
    val communityId: Long,
    val communityPostCategoryId: Long?,
    val communityPostCategoryName: String?,
    val title: String,
    val memberId: Long,
    val memberName: String?,
    val viewCount: Long,
    val commentCount: Long,
    val createdAt: LocalDateTime,
)
