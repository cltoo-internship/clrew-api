package com.mooncademy.application.module.community.dto

import com.querydsl.core.annotations.QueryProjection
import java.time.LocalDateTime

/** 내가 댓글을 단 게시글. 글마다 한 행이고 my* 필드는 그 글에 내가 단 가장 최근 댓글이다. */
data class MyCommentedPostResponse @QueryProjection constructor(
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
    val myCommentId: Long,
    val myCommentContent: String,
    val myCommentedAt: LocalDateTime,
)
