package com.mooncademy.application.module.auth.dto

import com.mooncademy.application.module.member.enums.MemberRole

data class AuthenticatedMember(
    val memberId: Long,
    val role: MemberRole,
)
