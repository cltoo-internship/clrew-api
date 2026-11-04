package com.mooncademy.application.module.challenge.dto

import java.time.LocalDateTime

data class MyRaceCertificationsResponse(
    val raceId: Long,
    val name: String,
    val startAt: LocalDateTime,
    val firstWeekNumber: Int,
    val currentWeekNumber: Int?,
    val certificationCount: Int,
    val totalDistanceKm: Double,
    val achievedWeekNumbers: List<Int>,
    val weeks: List<MyCertificationWeekResponse>,
)
