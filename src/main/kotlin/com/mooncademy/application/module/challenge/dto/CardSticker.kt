package com.mooncademy.application.module.challenge.dto

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size

// 사진 인증카드의 꾸밈 스티커. certification.card_stickers(jsonb) 배열의 원소로 저장한다
data class CardSticker(
    @field:NotBlank(message = "스티커가 올바르지 않습니다.")
    @field:Size(max = 50, message = "스티커가 올바르지 않습니다.")
    val stickerKey: String,

    // x, y 는 카드 안 위치(%)
    @field:Min(0, message = "스티커 위치가 올바르지 않습니다.")
    @field:Max(100, message = "스티커 위치가 올바르지 않습니다.")
    val x: Double,

    @field:Min(0, message = "스티커 위치가 올바르지 않습니다.")
    @field:Max(100, message = "스티커 위치가 올바르지 않습니다.")
    val y: Double,

    @field:Positive(message = "스티커 크기가 올바르지 않습니다.")
    val scale: Double,

    // 각도(도)
    val rotation: Double,
)
