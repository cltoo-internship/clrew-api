package com.mooncademy.application.module.race.dto

import com.querydsl.core.annotations.QueryProjection
import java.time.LocalDateTime

data class MyBookmarkedRaceResponse @QueryProjection constructor(
    val raceId: Long,
    val name: String,
    val startAt: LocalDateTime,
)
