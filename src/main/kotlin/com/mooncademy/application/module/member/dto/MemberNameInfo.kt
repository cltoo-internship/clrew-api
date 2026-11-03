package com.mooncademy.application.module.member.dto

import com.querydsl.core.annotations.QueryProjection

data class MemberNameInfo @QueryProjection constructor(
    val id: Long,
    val name: String,
)
