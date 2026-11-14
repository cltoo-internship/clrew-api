package com.mooncademy.application.module.challenge.dto

import java.time.LocalDate
import java.time.LocalDateTime

data class MyCertifiedRaceResponse(
    val raceId: Long,
    val name: String,
    val startAt: LocalDateTime,
    val myCertificationCount: Long,
    val latestRunDate: LocalDate,
    // 가장 최근 인증이 속한 주차. 마이(M1) 챌린지 인증 기록에 이 주차의 인증카드만 보여준다
    val latestWeek: MyCertificationWeekResponse,
)
