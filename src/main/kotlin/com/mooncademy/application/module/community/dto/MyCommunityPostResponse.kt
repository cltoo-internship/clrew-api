package com.mooncademy.application.module.community.dto

import com.querydsl.core.annotations.QueryProjection
import java.time.LocalDateTime

data class MyCommunityPostResponse @QueryProjection constructor(
    val communityPostId: Long,
    val communityId: Long,
    val raceId: Long,
    val raceName: String?,
    val communityPostCategoryName: String?,
    val title: String,
    /** 본문 앞부분 (최대 CommunityPostRepositorySupport.CONTENT_PREVIEW_LENGTH 자) */
    val contentPreview: String,
    val commentCount: Long,
    val createdAt: LocalDateTime,
)
