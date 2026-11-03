package com.mooncademy.application.module.race.dto

import com.querydsl.core.annotations.QueryProjection
import java.time.LocalDateTime

// 러닝 인증 검사, 응답에 필요한 대회 값
data class RaceChallengeInfo @QueryProjection constructor(
    val id: Long,
    val name: String,
    val shortName: String?,
    val startAt: LocalDateTime,
)
