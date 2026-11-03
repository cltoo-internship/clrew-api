package com.mooncademy.application.module.member.dto

import com.mooncademy.application.module.member.enums.RunningKeyword
import com.mooncademy.application.module.member.enums.RunningPace
import jakarta.validation.constraints.Size

data class OnboardingRequest(
    val interestKeywords: List<RunningKeyword> = emptyList(),
    val runningPace: RunningPace? = null,
    @field:Size(max = 20, message = "관심 대회는 20개까지 고를 수 있습니다.")
    val bookmarkedRaceIds: List<Long> = emptyList(),
)
