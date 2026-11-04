package com.mooncademy.application.module.challenge.dto

import com.mooncademy.application.module.challenge.enums.CardRecordColor
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Positive

// 사진 인증카드의 기록 스티커. certification.card_record(jsonb) 로 저장한다
data class CardRecord(
    @field:Min(1, message = "기록 스타일이 올바르지 않습니다.")
    @field:Max(4, message = "기록 스타일이 올바르지 않습니다.")
    val style: Int,

    val color: CardRecordColor,

    // x, y는 카드 안 위치(%)
    @field:Min(0, message = "기록 위치가 올바르지 않습니다.")
    @field:Max(100, message = "기록 위치가 올바르지 않습니다.")
    val x: Double,

    @field:Min(0, message = "기록 위치가 올바르지 않습니다.")
    @field:Max(100, message = "기록 위치가 올바르지 않습니다.")
    val y: Double,

    @field:Positive(message = "기록 크기가 올바르지 않습니다.")
    val scale: Double,

    // 각도
    val rotation: Double,
)
