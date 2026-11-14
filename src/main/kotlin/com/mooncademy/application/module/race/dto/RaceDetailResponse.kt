package com.mooncademy.application.module.race.dto

import com.mooncademy.application.module.race.entity.Race
import com.mooncademy.application.module.race.enums.RaceProductType
import com.mooncademy.application.module.race.enums.RaceRegistrationStatus
import com.mooncademy.application.util.DateTimeUtils
import com.querydsl.core.annotations.QueryProjection
import java.time.LocalDate
import java.time.LocalDateTime

data class RaceDetailResponse(
    val id: Long,
    val name: String,
    val location: String,
    val startAt: LocalDateTime,
    val imageUrl: String?,
    val registrationStartDate: LocalDate?,
    val registrationEndDate: LocalDate?,
    val registrationUrl: String?,
    val bookmarkedMemberCount: Long,
    val certifiedMemberCount: Long,
    val communityId: Long,
    val productType: RaceProductType?,
    private val rawCourses: String?,
    val appliedByMe: Boolean,
    val bookmarkedByMe: Boolean,
    // 최근 인증 순 최대 3명 (RaceService.RECENT_CERTIFIED_MEMBER_LIMIT)
    val certifiedMembers: List<RaceCertifiedMemberResponse>,
) {
    @QueryProjection
    constructor(
        id: Long,
        name: String,
        location: String,
        startAt: LocalDateTime,
        imageUrl: String?,
        registrationStartDate: LocalDate?,
        registrationEndDate: LocalDate?,
        registrationUrl: String?,
        bookmarkedMemberCount: Long,
        certifiedMemberCount: Long,
        communityId: Long,
        productType: RaceProductType?,
        rawCourses: String?,
    ) : this(
        id = id,
        name = name,
        location = location,
        startAt = startAt,
        imageUrl = imageUrl,
        registrationStartDate = registrationStartDate,
        registrationEndDate = registrationEndDate,
        registrationUrl = registrationUrl,
        bookmarkedMemberCount = bookmarkedMemberCount,
        certifiedMemberCount = certifiedMemberCount,
        communityId = communityId,
        productType = productType,
        rawCourses = rawCourses,
        appliedByMe = false,
        bookmarkedByMe = false,
        certifiedMembers = emptyList(),
    )

    // FULL · HALF · TEN_KM · FIVE_KM, 또는 클투에 직접 적힌 거리 문구. 모르면 빈 목록
    val courses: List<String> = Race.splitCourses(rawCourses)

    val registrationStatus: RaceRegistrationStatus =
        RaceRegistrationStatus.of(registrationStartDate, registrationEndDate, startAt, LocalDate.now(DateTimeUtils.SEOUL_ZONE))
}
