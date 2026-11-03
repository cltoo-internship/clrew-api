package com.mooncademy.application.module.challenge.dto

import java.time.LocalDateTime

data class CertifiedRaceResponse(
    val raceId: Long,
    val name: String,
    val startAt: LocalDateTime,
    val myCertificationCount: Int,
    val requiredCount: Int,
    val weekAchievedByMe: Boolean,
)
