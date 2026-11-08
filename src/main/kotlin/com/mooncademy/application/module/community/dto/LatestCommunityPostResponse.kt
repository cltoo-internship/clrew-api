package com.mooncademy.application.module.community.dto

import com.querydsl.core.annotations.QueryProjection

// 커뮤니티 탭 정보 나눠요에 보이는 최신 게시글 1개
data class LatestCommunityPostResponse @QueryProjection constructor(
    val communityPostId: Long,
    val communityId: Long,
    val title: String,
    val commentCount: Long,
)
