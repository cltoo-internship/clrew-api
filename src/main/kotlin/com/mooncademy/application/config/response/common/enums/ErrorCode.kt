package com.mooncademy.application.config.response.common.enums

/**
 * 응답 봉투(ApiError.errorCode)에 실리는 공통 에러 코드.
 * 프론트는 이 코드로 분기한다. 도메인별 세부 코드가 필요하면 도메인 패키지에 별도 enum 을 만들고
 * ApiResponseUtil 에 전용 fail 함수를 추가한다.
 */
enum class ErrorCode(
    val value: String,
) {
    E000("E000"), // 예상치 못한 Exception
    E001("E001"), // 사용자(요청자) 에러
    E002("E002"), // 권한/역할 에러
    E003("E003"), // 약관/정책 에러
    E004("E004"), // 도메인 비즈니스 에러 (AppException 기본값)
    E005("E005"), // 파라미터/유효성 검사 에러
    E006("E006"), // 챌린지 인증 마감 (대회 당일 23:59 이후 인증 시도)
}
