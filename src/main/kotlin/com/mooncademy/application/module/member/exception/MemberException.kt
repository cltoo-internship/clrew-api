package com.mooncademy.application.module.member.exception

import com.mooncademy.application.config.response.common.enums.ErrorCode
import com.mooncademy.application.config.response.error.exception.AppException
import org.springframework.http.HttpStatus

sealed class MemberException(
    statusCode: HttpStatus,
    message: String,
    cause: Throwable? = null,
    errorCode: ErrorCode = ErrorCode.E004,
) : AppException(statusCode, message, cause, errorCode) {

    class MemberNotFoundException(
        message: String = "회원 정보를 찾을 수 없습니다.",
    ) : MemberException(HttpStatus.NOT_FOUND, message)

    class MemberDuplicateEmailException(
        message: String = "이미 가입된 이메일입니다.",
        cause: Throwable? = null,
    ) : MemberException(HttpStatus.CONFLICT, message, cause)

    class MemberDuplicateNameException(
        message: String = "이미 사용 중인 닉네임입니다.",
        cause: Throwable? = null,
    ) : MemberException(HttpStatus.CONFLICT, message, cause)
}
