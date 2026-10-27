package com.mooncademy.application.module.community.dto

import com.querydsl.core.annotations.QueryProjection

data class CommunityResponse @QueryProjection constructor(
    val id: Long,
    val raceId: Long,
    val memberCount: Long,
)
