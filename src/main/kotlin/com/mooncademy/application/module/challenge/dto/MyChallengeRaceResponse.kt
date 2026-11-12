package com.mooncademy.application.module.challenge.dto

import java.time.LocalDateTime

data class MyChallengeRaceResponse(
    val raceId: Long,
    val name: String,
    val startAt: LocalDateTime,
    val currentWeekNumber: Int?,
    val missionTitle: String?,
    val certifiedTodayByMe: Boolean,
    /** 오늘 내가 이 대회로 올린 인증 id. [오늘 인증 완료] 에서 내 인증카드 상세(M1-2-2)로 보낼 때 쓴다. 오늘 인증하지 않았으면 null */
    val todayCertificationId: Long?,
    val weekAchievedByMe: Boolean,
    val certifiableToday: Boolean,
)
