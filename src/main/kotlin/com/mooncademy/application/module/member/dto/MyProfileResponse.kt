package com.mooncademy.application.module.member.dto

import com.mooncademy.application.module.member.enums.MemberRole
import com.mooncademy.application.module.member.enums.RunningKeyword
import com.mooncademy.application.module.member.enums.RunningPace
import com.querydsl.core.annotations.QueryProjection
import java.time.LocalDateTime

/** 내 프로필: 본인에게만 보여주는 member 정보 (email·role·맞춤 대회 찾기 값 포함) */
data class MyProfileResponse(
    val id: Long,
    val email: String,
    val name: String,
    val role: MemberRole,
    val runningPace: RunningPace?,
    val interestKeywords: List<RunningKeyword>,
    val createdAt: LocalDateTime,
) {
    @QueryProjection
    constructor(
        id: Long,
        email: String,
        name: String,
        role: MemberRole,
        runningPace: RunningPace?,
        createdAt: LocalDateTime,
    ) : this(id, email, name, role, runningPace, emptyList(), createdAt)
}
