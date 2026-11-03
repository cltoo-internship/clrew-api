package com.mooncademy.application.module.race.dto

import com.mooncademy.application.module.race.enums.RaceRegistrationStatus
import com.mooncademy.application.util.DateTimeUtils
import com.querydsl.core.annotations.QueryProjection
import java.time.LocalDate
import java.time.LocalDateTime

data class RaceDetailResponse @QueryProjection constructor(
    val id: Long,
    val name: String,
    val location: String,
    val startAt: LocalDateTime,
    val imageUrl: String?,
    val registrationStartDate: LocalDate?,
    val registrationEndDate: LocalDate?,
    val registrationUrl: String?,
    val bookmarkedMemberCount: Long,
    val communityId: Long,
) {
    val registrationStatus: RaceRegistrationStatus =
        RaceRegistrationStatus.of(registrationStartDate, registrationEndDate, startAt, LocalDate.now(DateTimeUtils.SEOUL_ZONE))
}
