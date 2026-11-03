package com.mooncademy.application.module.challenge.dto

data class MyCertificationWeekResponse(
    val weekNumber: Int,
    val missionTitle: String,
    val myCertificationCount: Int,
    val requiredCount: Int,
    val weekAchievedByMe: Boolean,
    val certifications: List<MyCertificationResponse>,
)
