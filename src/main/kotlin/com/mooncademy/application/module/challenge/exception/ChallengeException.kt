package com.mooncademy.application.module.challenge.exception

import com.mooncademy.application.config.response.common.enums.ErrorCode
import com.mooncademy.application.config.response.error.exception.AppException
import org.springframework.http.HttpStatus

sealed class ChallengeException(
    statusCode: HttpStatus,
    message: String,
    cause: Throwable? = null,
    errorCode: ErrorCode = ErrorCode.E004,
) : AppException(statusCode, message, cause, errorCode) {

    class CertificationCardInvalidException(
        message: String = "인증카드 정보를 확인해 주세요.",
    ) : ChallengeException(HttpStatus.BAD_REQUEST, message, errorCode = ErrorCode.E005)

    class CertificationNotOpenException(
        message: String = "인증할 수 있는 기간이 아닌 챌린지가 있어요.",
    ) : ChallengeException(HttpStatus.BAD_REQUEST, message, errorCode = ErrorCode.E005)

    class CertificationClosedException(
        message: String = "인증이 마감됐어요.",
    ) : ChallengeException(HttpStatus.BAD_REQUEST, message, errorCode = ErrorCode.E006)

    class FinalWeekNotRaceDayException(
        message: String = "8주차 미션은 대회 당일에만 인증할 수 있어요.",
    ) : ChallengeException(HttpStatus.BAD_REQUEST, message, errorCode = ErrorCode.E005)

    class CertificationWeekMismatchException(
        message: String = "같은 주차 챌린지끼리만 함께 인증할 수 있어요.",
    ) : ChallengeException(HttpStatus.BAD_REQUEST, message, errorCode = ErrorCode.E005)

    class CertificationRaceDuplicatedException(
        message: String = "오늘 이미 인증한 챌린지가 있어요.",
        cause: Throwable? = null,
    ) : ChallengeException(HttpStatus.CONFLICT, message, cause, ErrorCode.E005)

    class WeekAlreadyAchievedException(
        message: String = "이번 주 목표를 이미 달성한 챌린지가 있어요.",
    ) : ChallengeException(HttpStatus.CONFLICT, message, errorCode = ErrorCode.E005)

    class CertifiedRaceNotFoundException(
        message: String = "이 대회에 인증한 기록이 없어요.",
    ) : ChallengeException(HttpStatus.NOT_FOUND, message)

    class CertificationNotFoundException(
        message: String = "인증을 찾을 수 없어요.",
    ) : ChallengeException(HttpStatus.NOT_FOUND, message)
}
