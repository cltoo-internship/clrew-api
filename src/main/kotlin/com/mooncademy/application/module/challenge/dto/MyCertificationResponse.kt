package com.mooncademy.application.module.challenge.dto

import java.time.LocalDate

data class MyCertificationResponse(
    val id: Long,
    val weekNumber: Int,
    val raceId: Long,
    val raceName: String,
    val imageUrl: String?,
    val card: CertificationCardDesign,
    val runDate: LocalDate,
    val distanceKm: Double,
    val durationSeconds: Int,
    val reactions: List<CertificationReactionResponse>,
)
