package com.mooncademy.application.module.member.dto

import com.mooncademy.application.module.member.enums.RunningKeyword
import com.mooncademy.application.module.member.enums.RunningPace

data class OnboardingRequest(
    val interestKeywords: List<RunningKeyword> = emptyList(),
    val runningPace: RunningPace? = null,
)
