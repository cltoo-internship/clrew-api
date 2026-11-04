package com.mooncademy.application.module.challenge.dto

data class CertifiableWeekResponse(
    val weekNumber: Int,
    val missionTitle: String,
    val races: List<CertifiableRaceResponse>,
)
