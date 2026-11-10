package com.mooncademy.application.module.challenge.dto

import java.time.LocalDateTime

data class RaceChallengeListItemResponse(
    val raceId: Long,
    val name: String,
    val startAt: LocalDateTime,
    // 대회가 끝났으면 null
    val currentWeek: ChallengeWeekResponse?,
    // 내가 이 대회를 인증했거나 관심 등록했으면 true. 비회원은 항상 false
    val participating: Boolean,
    val ended: Boolean,
)
