package com.mooncademy.application.module.challenge.dto

import com.querydsl.core.annotations.QueryProjection

data class RaceMemberCertificationCount @QueryProjection constructor(
    val raceId: Long,
    val certificationCount: Long,
)
