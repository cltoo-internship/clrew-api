package com.mooncademy.application.module.challenge.dto

import java.time.LocalDate

data class ChallengeWeekResponse(
    val weekNumber: Int,
    val missionTitle: String,
    val missionDescription: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val requiredCount: Int,
    val todayCertifiedCount: Long,
    val weekAchievedCount: Int,
    val todayCertifiedMembers: List<TodayCertifiedMemberResponse>,
    val goalCount: Int,
    val myCertificationCount: Int,
    val certifiedTodayByMe: Boolean,
    val certifiableToday: Boolean,
    val todayCertificationId: Long?,
    val weekAchievedByMe: Boolean,
)
