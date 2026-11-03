package com.mooncademy.application.module.race.exception

import com.mooncademy.application.config.response.common.enums.ErrorCode
import com.mooncademy.application.config.response.error.exception.AppException
import org.springframework.http.HttpStatus

sealed class RaceException(
    statusCode: HttpStatus,
    message: String,
    cause: Throwable? = null,
    errorCode: ErrorCode = ErrorCode.E004,
) : AppException(statusCode, message, cause, errorCode) {

    class RaceNotFoundException(
        message: String = "대회를 찾을 수 없습니다.",
    ) : RaceException(HttpStatus.NOT_FOUND, message)

    class RaceDuplicatedSourceException(
        message: String = "이미 등록된 대회입니다.",
        cause: Throwable? = null,
    ) : RaceException(HttpStatus.CONFLICT, message, cause)

    class RaceFetchAlreadyRunningException(
        message: String = "대회 정보를 이미 가져오는 중입니다. 잠시 후 다시 시도해 주세요.",
    ) : RaceException(HttpStatus.CONFLICT, message)
}
