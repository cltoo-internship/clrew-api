package com.mooncademy.application.config.response.error.exception

import com.mooncademy.application.config.response.common.enums.ErrorCode
import org.springframework.http.HttpStatus

/**
 * 모든 도메인 예외의 부모.
 *
 * 도메인별로 sealed class 를 만들어 이 클래스를 상속하면 GlobalExceptionHandler.appException 이 한 번에 처리한다.
 * (statusCode 로 HTTP 상태, errorCode 로 응답 봉투의 코드가 결정된다)
 *
 * 예시:
 * ```
 * sealed class SampleException(
 *     statusCode: HttpStatus,
 *     message: String,
 *     cause: Throwable? = null,
 *     errorCode: ErrorCode = ErrorCode.E004,
 * ) : AppException(statusCode, message, cause, errorCode) {
 *
 *     class SampleNotFoundException(
 *         message: String = "샘플 정보를 찾을 수 없습니다.",
 *         cause: Throwable? = null,
 *     ) : SampleException(HttpStatus.NOT_FOUND, message, cause)
 *
 *     class SampleValidationException(
 *         message: String,
 *         cause: Throwable? = null,
 *     ) : SampleException(HttpStatus.BAD_REQUEST, message, cause, ErrorCode.E005)
 * }
 * ```
 */
open class AppException(
    val statusCode: HttpStatus,
    override val message: String,
    cause: Throwable? = null,
    val errorCode: ErrorCode = ErrorCode.E004,
    // 필드별 오류 메시지 (예: {"email": "형식이 올바르지 않습니다."}). 없으면 null.
    val errorMessages: Map<String, String>? = null,
) : RuntimeException(message, cause) {

    class AppControllerException(
        message: String = "공통 컨트롤러 에러가 발생했습니다.",
        cause: Throwable? = null,
        errorCode: ErrorCode = ErrorCode.E000,
    ) : AppException(HttpStatus.BAD_REQUEST, message, cause, errorCode)

    class AppServiceException(
        message: String = "공통 서비스 에러가 발생했습니다.",
        cause: Throwable? = null,
        errorCode: ErrorCode = ErrorCode.E000,
    ) : AppException(HttpStatus.BAD_REQUEST, message, cause, errorCode)
}
