package com.mooncademy.application.module.challenge.dto

data class CreateCertificationResponse(
    val certificationId: Long,
    val weekNumber: Int,
    val races: List<CertifiedRaceResponse>,
)
