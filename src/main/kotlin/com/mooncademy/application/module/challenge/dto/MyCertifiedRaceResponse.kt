package com.mooncademy.application.module.challenge.dto

import com.querydsl.core.annotations.QueryProjection
import java.time.LocalDateTime

data class MyCertifiedRaceResponse @QueryProjection constructor(
    val raceId: Long,
    val name: String,
    val startAt: LocalDateTime,
    val myCertificationCount: Long,
)
