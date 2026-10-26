package com.mooncademy.application.module.member.dto

import com.querydsl.core.annotations.QueryProjection
import java.time.LocalDateTime

/** 회원 프로필: 다른 회원에게 공개하는 member 정보. email·role 같은 비공개 컬럼은 넣지 않는다. */
data class MemberProfileResponse @QueryProjection constructor(
    val id: Long,
    val name: String,
    val createdAt: LocalDateTime,
)
