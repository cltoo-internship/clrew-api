package com.mooncademy.application.module.member.dto

import com.mooncademy.application.module.member.enums.MemberRole
import com.querydsl.core.annotations.QueryProjection
import java.time.LocalDateTime

/** 내 프로필: 본인에게만 보여주는 member 정보 (email·role 포함) */
data class MyProfileResponse @QueryProjection constructor(
    val id: Long,
    val email: String,
    val name: String,
    val role: MemberRole,
    val createdAt: LocalDateTime,
)
