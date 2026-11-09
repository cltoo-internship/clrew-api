package com.mooncademy.application.module.challenge.dto

import java.time.LocalDate

data class ChallengePreviousWeekResponse(
    val weekNumber: Int,
    val missionTitle: String,
    val missionDescription: String,
    val certifiedCount: Int,
    val startDate: LocalDate,
    val endDate: LocalDate,
)
