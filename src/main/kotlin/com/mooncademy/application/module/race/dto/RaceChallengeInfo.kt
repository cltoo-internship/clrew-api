package com.mooncademy.application.module.race.dto

import com.querydsl.core.annotations.QueryProjection
import java.time.LocalDateTime

data class RaceChallengeInfo @QueryProjection constructor(
    var id: Long,
    var name: String,
    val startAt: LocalDateTime,
) {
}
