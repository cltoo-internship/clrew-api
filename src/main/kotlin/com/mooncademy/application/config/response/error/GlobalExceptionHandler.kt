package com.mooncademy.application.config.response.error

import com.mooncademy.application.config.logger.filter.MdcLoggingFilter
import com.mooncademy.application.config.logger.util.ExceptionDistiller
import com.mooncademy.application.config.logger.util.RequestInfoDistiller
import com.mooncademy.application.config.response.common.enums.ErrorCode
import com.mooncademy.application.config.response.error.exception.AppException
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import jakarta.validation.ConstraintViolationException
import org.apache.catalina.connector.ClientAbortException
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.context.MessageSource
import org.springframework.context.i18n.LocaleContextHolder
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.HttpMediaTypeNotAcceptableException
import org.springframework.web.HttpMediaTypeNotSupportedException
import org.springframework.web.HttpRequestMethodNotSupportedException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.multipart.MaxUploadSizeExceededException
import org.springframework.web.multipart.support.MissingServletRequestPartException
import org.springframework.web.servlet.HandlerMapping
import org.springframework.web.servlet.resource.NoResourceFoundException

/**
 * 모든 컨트롤러 예외를 ApiResponse 봉투로 바꿔 내려준다.
 *
 * 규칙
 *  - 도메인 예외는 AppException 을 상속하면 appException 핸들러가 statusCode/errorCode 를 그대로 써서 응답한다.
 *    전용 응답 형식이 필요할 때만 핸들러를 추가한다.
 *  - 모든 @ExceptionHandler 는 아래 logError/logWarn 중 하나를 반드시 직접 호출한다.
 *    ApiLoggingAspect 의 후처리 로그만 사용하면 logger_name 이 globalExceptionErrorLogger 로 기록되어
 *    GlobalExceptionHandler 클래스명으로 검색할 때 누락된다.
 *  - 클라이언트 입력 오류(400 계열)는 logWarn, 서버가 책임져야 하는 오류는 logError.
 */
@RestControllerAdvice
class GlobalExceptionHandler(
    private val messageSource: MessageSource,
) {
    private val log = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    private fun Throwable.stackTraceToString(): String = ExceptionDistiller.getEssentialStackTrace(this)

    private fun logError(message: String, httpStatus: HttpStatus = HttpStatus.BAD_REQUEST) {
        putExceptionHandlerMdc(httpStatus)
        log.error("${RequestInfoDistiller().getTextSafely()}\n$message")
    }

    private fun logWarn(message: String, httpStatus: HttpStatus = HttpStatus.BAD_REQUEST) {
        putExceptionHandlerMdc(httpStatus)
        log.warn("${RequestInfoDistiller().getTextSafely()}\n$message")
    }

    private fun putExceptionHandlerMdc(httpStatus: HttpStatus) {
        try {
            MDC.put(MdcLoggingFilter.MDC_HTTP_STATUS, httpStatus.value().toString())

            val attrs = RequestContextHolder.getRequestAttributes() as? ServletRequestAttributes ?: return
            val request = attrs.request
            MDC.put(MdcLoggingFilter.MDC_REQUEST_URI, request.requestURI ?: "")

            val uriPattern = (request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE) as? String)
                ?: request.requestURI
                ?: return

            MDC.put(MdcLoggingFilter.MDC_URI_PATTERN, uriPattern)
        } catch (_: Exception) {
            // 예외 로깅용 MDC 구성 실패는 비즈니스 응답에 영향 주지 않는다.
        }
    }

    private fun msg(code: String, vararg args: Any?): String =
        messageSource.getMessage(code, args, LocaleContextHolder.getLocale())

    /** 도메인 예외 공통 처리. HTTP 상태는 예외의 statusCode 를 그대로 따른다. */
    @ExceptionHandler(AppException::class)
    fun appException(ex: AppException): ResponseEntity<ApiResponse<Nothing>> {
        if (ex.statusCode.is5xxServerError) {
            logError("${ex.javaClass.simpleName} exception stacktrace: ${ex.stackTraceToString()}", ex.statusCode)
        } else {
            logWarn("${ex.javaClass.simpleName} exception stacktrace: ${ex.stackTraceToString()}", ex.statusCode)
        }
        return ApiResponseUtil.fail(ex.message, null, ex.errorCode, ex.errorMessages, ex, ex.statusCode)
    }

    /** 그 외 모든 예외: 500. 여기로 떨어지는 예외가 반복되면 전용 핸들러나 AppException 으로 정리한다. */
    @ExceptionHandler(Exception::class)
    fun handleException(ex: Exception): ResponseEntity<ApiResponse<Nothing>> {
        logError("Exception handler Error : ${ex.stackTraceToString()}", HttpStatus.INTERNAL_SERVER_ERROR)
        return ApiResponseUtil.error(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.E000, msg("error.unexpected"), null, ex)
    }

    /**
     * @Valid + @RequestBody 의 유효성 검사 실패.
     * 프론트가 필드별로 표시할 수 있게 errorMessages 에 {필드: 메시지} 를 함께 내려준다.
     */
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun requestBodyNotValid(ex: MethodArgumentNotValidException): ResponseEntity<ApiResponse<Nothing>> {
        val errorMessages = extractMethodArgumentNotValidErrors(ex)
        val errorMessage = ex.bindingResult.fieldErrors.firstOrNull()?.defaultMessage ?: msg("validation.invalid.input")
        logWarn("MethodArgumentNotValidException exception stacktrace: ${ex.stackTraceToString()}")
        return ApiResponseUtil.fail(errorMessage, null, ErrorCode.E005, errorMessages, ex)
    }

    /** @Validated + @RequestParam/@PathVariable 의 유효성 검사 실패 */
    @ExceptionHandler(ConstraintViolationException::class)
    fun requestParamNotValidated(ex: ConstraintViolationException): ResponseEntity<ApiResponse<Nothing>> {
        val errorMessage = ex.constraintViolations.firstOrNull()?.message ?: ex.message ?: msg("validation.invalid.input")
        logWarn("ConstraintViolationException exception stacktrace: ${ex.stackTraceToString()}")
        return ApiResponseUtil.fail(errorMessage, null, ErrorCode.E005, null, ex)
    }

    /** @RequestParam 누락 */
    @ExceptionHandler(MissingServletRequestParameterException::class)
    fun requestParamMissing(ex: MissingServletRequestParameterException): ResponseEntity<ApiResponse<Nothing>> {
        logWarn("MissingServletRequestParameterException exception stacktrace: ${ex.stackTraceToString()}")
        return ApiResponseUtil.fail(msg("validation.param.missing", ex.parameterName), null, ErrorCode.E005, null, ex)
    }

    /** multipart 요청에 @RequestPart 파트(예: file) 누락 */
    @ExceptionHandler(MissingServletRequestPartException::class)
    fun requestPartMissing(ex: MissingServletRequestPartException): ResponseEntity<ApiResponse<Nothing>> {
        logWarn("MissingServletRequestPartException exception stacktrace: ${ex.stackTraceToString()}")
        val errorMessage = msg("validation.param.missing", ex.requestPartName)
        return ApiResponseUtil.fail(errorMessage, null, ErrorCode.E005, null, ex)
    }

    /** spring.servlet.multipart.max-file-size / max-request-size 초과. */
    @ExceptionHandler(MaxUploadSizeExceededException::class)
    fun uploadSizeExceeded(ex: MaxUploadSizeExceededException): ResponseEntity<ApiResponse<Nothing>> {
        logWarn("MaxUploadSizeExceededException: ${ex.message}", HttpStatus.PAYLOAD_TOO_LARGE)
        val errorMessage = msg("validation.upload.size.exceeded")
        return ApiResponseUtil.error(HttpStatus.PAYLOAD_TOO_LARGE, ErrorCode.E005, errorMessage, null, ex)
    }

    /**
     * @RequestParam / @PathVariable 타입 변환 실패 (예: enum 에 없는 값, 숫자 자리에 문자열).
     * 외부에서 파라미터를 임의 조작한 요청도 여기로 떨어지므로 서버 오류(500/ERROR)가 아닌 클라이언트 입력 오류(400/WARN)로 처리한다.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun requestParamTypeMismatch(ex: MethodArgumentTypeMismatchException): ResponseEntity<ApiResponse<Nothing>> {
        logWarn("MethodArgumentTypeMismatchException exception stacktrace: ${ex.stackTraceToString()}")
        return ApiResponseUtil.fail(msg("validation.param.type.mismatch", ex.name, ex.value), null, ErrorCode.E005, null, ex)
    }

    /** 요청 본문이 JSON 으로 파싱되지 않음 (깨진 JSON, 타입 불일치 등) */
    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun requestBodyUnreadable(ex: HttpMessageNotReadableException): ResponseEntity<ApiResponse<Nothing>> {
        logWarn("HttpMessageNotReadableException: ${ex.stackTraceToString()}")
        return ApiResponseUtil.fail(msg("validation.body.unreadable"), null, ErrorCode.E005, null, ex)
    }

    /** 없는 경로(정적 리소스 포함) 요청. Spring 6.1 부터 NoResourceFoundException 으로 올라오며 500 이 되지 않게 404 로 정리한다. */
    @ExceptionHandler(NoResourceFoundException::class)
    fun noResourceFound(ex: NoResourceFoundException): ResponseEntity<ApiResponse<Nothing>> {
        logWarn("NoResourceFoundException: ${ex.message}", HttpStatus.NOT_FOUND)
        return ApiResponseUtil.error(HttpStatus.NOT_FOUND, ErrorCode.E005, ex.message ?: "Not Found", null, ex)
    }

    /** 지원하지 않는 HTTP 메서드 */
    @ExceptionHandler(HttpRequestMethodNotSupportedException::class)
    fun methodNotSupported(ex: HttpRequestMethodNotSupportedException): ResponseEntity<ApiResponse<Nothing>> {
        logWarn("HttpRequestMethodNotSupportedException: ${ex.message}", HttpStatus.METHOD_NOT_ALLOWED)
        return ApiResponseUtil.error(HttpStatus.METHOD_NOT_ALLOWED, ErrorCode.E005, ex.message ?: "Method Not Allowed", null, ex)
    }


    /**
     * 컨트롤러가 읽을 수 없는 Content-Type. 예: multipart 의 JSON 파트에 application/json 을 지정하지 않음.
     * 클라이언트 입력 오류이므로 500/ERROR 가 아닌 415/WARN 으로 처리한다.
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException::class)
    fun mediaTypeNotSupported(ex: HttpMediaTypeNotSupportedException): ResponseEntity<ApiResponse<Nothing>> {
        logWarn("HttpMediaTypeNotSupportedException: ${ex.message}", HttpStatus.UNSUPPORTED_MEDIA_TYPE)
        val errorMessage = msg("validation.media.type.not.supported")
        return ApiResponseUtil.fail(errorMessage, null, ErrorCode.E005, null, ex, HttpStatus.UNSUPPORTED_MEDIA_TYPE)
    }

    /**
     * Accept 헤더에 맞는 응답 형식이 없거나 헤더를 해석할 수 없음.
     * 응답을 쓸 때 Accept 를 다시 따지면 본문이 버려지거나 또 실패하므로 Content-Type 을 JSON 으로 고정한다.
     */
    @ExceptionHandler(HttpMediaTypeNotAcceptableException::class)
    fun mediaTypeNotAcceptable(ex: HttpMediaTypeNotAcceptableException): ResponseEntity<ApiResponse<Nothing>> {
        logWarn("HttpMediaTypeNotAcceptableException: ${ex.message}", HttpStatus.NOT_ACCEPTABLE)
        val errorMessage = msg("validation.media.type.not.acceptable")
        val response = ApiResponseUtil.fail<Nothing>(
            errorMessage,
            null,
            ErrorCode.E005,
            null,
            ex,
            HttpStatus.NOT_ACCEPTABLE,
        )
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE)
            .contentType(MediaType.APPLICATION_JSON)
            .body(response.body)
    }

    /*
     *  DB Layer 에서 throw 되는 오류. 유니크 제약·CHECK 가 최종 무결성 안전망이므로, 동시 요청으로 애플리케이션 검사를 통과한
     *  중복이 여기로 떨어진다. 제약조건 이름을 메시지에서 찾아 사용자 문구로 바꿔준다.
     *  새 유니크/CHECK 제약을 추가하면 여기 when 분기와 i18n 문구도 같이 추가한다.
     *    contains("uq_sample_name") -> msg("data.integrity.sample.duplicate_name")
     */
    @ExceptionHandler(DataIntegrityViolationException::class)
    fun dataIntegrityException(ex: DataIntegrityViolationException): ResponseEntity<ApiResponse<Nothing>> {
        val message = ex.message.orEmpty()

        @Suppress("unused")
        fun contains(token: String) = message.contains(token)

        val errorMessage = when {
            // contains("uq_sample_name") -> msg("data.integrity.sample.duplicate_name")
            else -> msg("data.integrity.violation")
        }

        logError("DataIntegrityViolationException exception stacktrace: ${ex.stackTraceToString()}")
        return ApiResponseUtil.fail(errorMessage, null, ErrorCode.E005, null, ex)
    }

    /** 클라이언트가 응답을 받기 전에 연결을 끊음 (브라우저 새로고침 등). 서버 오류가 아니라 WARN. */
    @ExceptionHandler(ClientAbortException::class)
    fun handleClientAbortException(ex: ClientAbortException): ResponseEntity<ApiResponse<Nothing>> {
        logWarn("ClientAbortException stacktrace: ${ex.stackTraceToString()}")
        return ApiResponseUtil.fail(ex.message.toString(), null, ErrorCode.E002, null, ex)
    }

    companion object {
        fun extractMethodArgumentNotValidErrors(ex: MethodArgumentNotValidException): Map<String, String> =
            ex.bindingResult.fieldErrors.associate { it.field to (it.defaultMessage ?: "유효하지 않은 값입니다.") }
    }
}
