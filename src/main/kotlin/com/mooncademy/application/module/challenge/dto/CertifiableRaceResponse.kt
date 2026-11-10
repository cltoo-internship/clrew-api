package com.mooncademy.application.module.challenge.dto

import java.time.LocalDateTime

data class CertifiableRaceResponse(
    val raceId: Long,
    val name: String,
    val startAt: LocalDateTime,
    val certificationClosedAt: LocalDateTime,
    val myCertificationCount: Int,
    val requiredCount: Int,
    val certifiedTodayByMe: Boolean,
    val weekAchievedByMe: Boolean,
)
