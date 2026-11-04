package com.mooncademy.application.module.challenge.dto

import com.mooncademy.application.module.challenge.enums.CheerEmoji
import com.querydsl.core.annotations.QueryProjection

// 인증별, 이모지별 응원 수 조회 결과
data class CertificationReactionCount @QueryProjection constructor(
    val certificationId: Long,
    val emoji: CheerEmoji,
    val count: Long,
)
