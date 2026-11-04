package com.mooncademy.application.module.race.dto

import com.fasterxml.jackson.annotation.JsonIgnore
import jakarta.validation.constraints.AssertTrue
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.time.LocalDate
import java.time.LocalDateTime

data class RaceUpdateRequest(
    @field:NotBlank(message = "대회명을 입력해주세요.")
    @field:Size(max = 200, message = "대회명은 200자 이하로 입력해주세요.")
    val name: String,

    @field:NotBlank(message = "장소를 입력해주세요.")
    @field:Size(max = 300, message = "장소는 300자 이하로 입력해주세요.")
    val location: String,

    @field:NotNull(message = "대회 일시를 입력해주세요.")
    val startAt: LocalDateTime,

    @field:Size(max = 1000, message = "이미지 주소는 1000자 이하로 입력해주세요.")
    @field:Pattern(regexp = "^https?://.*", message = "이미지 주소는 http(s):// 로 시작해야 합니다.")
    val imageUrl: String?,

    val registrationStartDate: LocalDate?,

    val registrationEndDate: LocalDate?,

    @field:Size(max = 1000, message = "참가 신청 주소는 1000자 이하로 입력해주세요.")
    @field:Pattern(regexp = "^https?://.*", message = "참가 신청 주소는 http(s):// 로 시작해야 합니다.")
    val registrationUrl: String?,
) {
    // 검증 전용 값이라 API 스펙과 요청 본문에 드러나지 않게 한다
    @get:JsonIgnore
    @get:AssertTrue(message = "접수 마감일은 접수 시작일보다 빠를 수 없습니다.")
    val isRegistrationPeriodValid: Boolean
        get() = registrationStartDate == null || registrationEndDate == null || !registrationEndDate.isBefore(registrationStartDate)
}
