package com.mooncademy.application.module.community.dto

import com.querydsl.core.annotations.QueryProjection
import java.time.LocalDateTime

data class CommunityCommentResponse @QueryProjection constructor(
    val id: Long,
    val memberId: Long,
    val memberName: String?,
    val content: String,
    val createdAt: LocalDateTime,
)
