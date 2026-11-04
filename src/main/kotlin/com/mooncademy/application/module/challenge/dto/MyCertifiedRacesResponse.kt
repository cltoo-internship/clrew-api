package com.mooncademy.application.module.challenge.dto

data class MyCertifiedRacesResponse(
    val totalCertificationCount: Long,
    val races: List<MyCertifiedRaceResponse>,
)
