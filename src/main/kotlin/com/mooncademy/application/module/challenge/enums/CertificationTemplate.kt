package com.mooncademy.application.module.challenge.enums

// 인증카드 배경. colorCount는 템플릿의 색상 수이고, PHOTO는 색상을 고르지 않는다
enum class CertificationTemplate(
    val colorCount: Int,
) {
    PHOTO(0),
    BASIC(2),
    CHARACTER_1(2),
    CHARACTER_2(2),
    CHARACTER_COLOR(7),
}
