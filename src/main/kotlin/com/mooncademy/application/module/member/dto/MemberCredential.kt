package com.mooncademy.application.module.member.dto

import com.mooncademy.application.module.member.enums.MemberRole
import com.querydsl.core.annotations.QueryProjection

data class MemberCredential @QueryProjection constructor(
    val id: Long,
    val role: MemberRole,
    val password: String,
) {
    override fun toString(): String = "MemberCredential(id=$id, role=$role, password=***)"
}
