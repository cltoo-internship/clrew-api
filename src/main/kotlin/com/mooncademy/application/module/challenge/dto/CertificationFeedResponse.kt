package com.mooncademy.application.module.challenge.dto

import java.time.LocalDate
import java.time.LocalDateTime

data class CertificationFeedResponse(
    val id: Long,
    val raceId: Long,
    val raceShortName: String,
    val memberId: Long,
    val memberName: String?,
    val imageUrl: String?,
    val card: CertificationCardDesign,
    val runDate: LocalDate,
    val distanceKm: Double,
    val durationSeconds: Int,
    val reactions: List<CertificationReactionResponse>,
    val firstReactorName: String?,
    val reactorCount: Long,
    val mine: Boolean,
    val createdAt: LocalDateTime,
)
