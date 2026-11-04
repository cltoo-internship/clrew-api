package com.mooncademy.application.module.challenge.dto

import java.time.LocalDate
import java.time.LocalDateTime

data class ChallengeSummaryResponse(
    val raceId: Long,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val certificationClosedAt: LocalDateTime,
    val finalCertifiedCount: Long,
    val currentWeek: ChallengeWeekResponse?,
    val previousWeek: ChallengePreviousWeekResponse?,
)
