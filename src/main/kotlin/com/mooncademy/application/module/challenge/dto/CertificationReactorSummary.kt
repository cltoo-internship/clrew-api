package com.mooncademy.application.module.challenge.dto

import com.querydsl.core.annotations.QueryProjection

// 인증별 응원한 회원 수와 가장 먼저 남은 응원의 id
data class CertificationReactorSummary @QueryProjection constructor(
    val certificationId: Long,
    val reactorCount: Long,
    val firstReactionId: Long,
)
