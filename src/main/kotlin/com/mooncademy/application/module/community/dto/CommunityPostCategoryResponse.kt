package com.mooncademy.application.module.community.dto

import com.querydsl.core.annotations.QueryProjection

data class CommunityPostCategoryResponse @QueryProjection constructor(
    val id: Long,
    val name: String,
    val afterRaceOnly: Boolean,
)
