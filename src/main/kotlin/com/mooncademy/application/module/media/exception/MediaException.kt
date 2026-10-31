package com.mooncademy.application.module.media.exception

import com.mooncademy.application.config.response.common.enums.ErrorCode
import com.mooncademy.application.config.response.error.exception.AppException
import org.springframework.http.HttpStatus

sealed class MediaException(
    statusCode: HttpStatus,
    message: String,
    cause: Throwable? = null,
    errorCode: ErrorCode = ErrorCode.E004,
) : AppException(statusCode, message, cause, errorCode) {

    class MediaStorageFailedException(
        message: String = "파일 저장소 처리 중 오류가 발생했습니다.",
        cause: Throwable? = null,
    ) : MediaException(HttpStatus.INTERNAL_SERVER_ERROR, message, cause, ErrorCode.E000)
}
