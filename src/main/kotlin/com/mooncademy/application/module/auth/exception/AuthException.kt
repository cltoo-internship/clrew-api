package com.mooncademy.application.module.auth.exception

import com.mooncademy.application.config.response.common.enums.ErrorCode
import com.mooncademy.application.config.response.error.exception.AppException
import org.springframework.http.HttpStatus

sealed class AuthException(
    statusCode: HttpStatus,
    message: String,
    cause: Throwable? = null,
    errorCode: ErrorCode = ErrorCode.E002,
) : AppException(statusCode, message, cause, errorCode) {

    class UnauthorizedException(
        message: String = "로그인이 필요합니다.",
        cause: Throwable? = null,
    ) : AuthException(HttpStatus.UNAUTHORIZED, message, cause)

    class ForbiddenException(
        message: String = "접근 권한이 없습니다.",
        cause: Throwable? = null,
    ) : AuthException(HttpStatus.FORBIDDEN, message, cause)

    class LoginFailedException(
        message: String = "이메일 또는 비밀번호가 올바르지 않습니다.",
    ) : AuthException(HttpStatus.BAD_REQUEST, message, errorCode = ErrorCode.E001)
}
