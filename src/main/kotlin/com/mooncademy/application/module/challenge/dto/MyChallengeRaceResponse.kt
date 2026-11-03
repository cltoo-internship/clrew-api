package com.mooncademy.application.module.challenge.dto

import java.time.LocalDateTime

data class MyChallengeRaceResponse(
    val raceId: Long,
    val name: String,
    val startAt: LocalDateTime,
    val currentWeekNumber: Int?,
    val missionTitle: String?,
    val certifiedTodayByMe: Boolean,
    val weekAchievedByMe: Boolean,
    val certifiableToday: Boolean,
)
