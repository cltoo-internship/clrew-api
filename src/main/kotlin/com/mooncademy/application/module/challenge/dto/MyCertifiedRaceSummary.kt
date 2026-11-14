package com.mooncademy.application.module.challenge.dto

import com.querydsl.core.annotations.QueryProjection
import java.time.LocalDate
import java.time.LocalDateTime

// 내가 인증한 대회 하나의 집계. latestRunDate 는 이 대회에 남긴 내 인증 중 가장 최근 러닝 날짜다
data class MyCertifiedRaceSummary @QueryProjection constructor(
    val raceId: Long,
    val name: String,
    val startAt: LocalDateTime,
    val myCertificationCount: Long,
    val latestRunDate: LocalDate,
)
