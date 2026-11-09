package com.mooncademy.application.module.community.dto

import java.time.LocalDateTime

data class BookmarkedRaceCommunityPostsResponse(
    val raceId: Long,
    val name: String,
    val startAt: LocalDateTime,
    val communityId: Long,
    val communityPosts: List<LatestCommunityPostResponse>,
)
