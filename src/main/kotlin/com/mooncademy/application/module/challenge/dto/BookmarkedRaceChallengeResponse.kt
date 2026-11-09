package com.mooncademy.application.module.challenge.dto

import java.time.LocalDateTime

data class BookmarkedRaceChallengeResponse(
    val raceId: Long,
    val name: String,
    val startAt: LocalDateTime,
    val currentWeek: ChallengeWeekResponse,
)
