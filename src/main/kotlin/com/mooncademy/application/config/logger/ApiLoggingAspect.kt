package com.mooncademy.application.config.logger

import com.mooncademy.application.config.logger.filter.MdcLoggingFilter
import com.mooncademy.application.config.logger.util.RequestInfoDistiller
import com.mooncademy.application.config.logger.util.ResponseInfoDistiller
import com.mooncademy.application.config.response.error.GlobalExceptionHandler
import com.mooncademy.application.util.ApiResponse
import org.aspectj.lang.JoinPoint
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.AfterReturning
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.annotation.Pointcut
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Component
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes
import org.springframework.web.servlet.HandlerMapping

/**
 * CRUD 요청/응답 로그는 전부 여기서 남긴다. 서비스 코드에 log.info 를 흩뿌리지 않는다.
 *
 *  - 성공: @RestController 메서드를 감싸서 요청 정보 + 응답 본문을 controllerSuccessLogger 로 기록
 *  - 실패: GlobalExceptionHandler 가 리턴한 ApiResponse 를 받아 globalExceptionErrorLogger 로 기록
 *  - 두 경로 모두 uriPattern/httpStatus/durationMs/errorCode 를 MDC 에 넣어 JSON 로그 필드로 나가게 한다.
 */
@Aspect
@Component
class ApiLoggingAspect {

    private val controllerSuccessLogger = LoggerFactory.getLogger("controllerSuccessLogger")
    private val globalExceptionErrorLogger = LoggerFactory.getLogger("globalExceptionErrorLogger")

    /* 일반 API */
    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *)")
    fun controllerLayer() {}

    @Around("controllerLayer()")
    fun logAroundController(proceedingJoinPoint: ProceedingJoinPoint): Any? {
        val start = System.currentTimeMillis()
        val result = proceedingJoinPoint.proceed()
        val durationMs = System.currentTimeMillis() - start

        val uriPattern = putControllerMdc(result, durationMs)
        val requestText = RequestInfoDistiller().getTextSafely()
        val responseText = ResponseInfoDistiller().getTextSafely(result, uriPattern)

        controllerSuccessLogger.info("${requestText}${responseText}\n")
        return result
    }

    /* 모든 오류: GlobalExceptionHandler 의 @ExceptionHandler 가 리턴한 뒤 */
    @AfterReturning(
        pointcut = "within(com.mooncademy.application.config.response.error..*)",
        returning = "returnValue",
    )
    fun endpointAfterExceptionReturning(joinPoint: JoinPoint, returnValue: Any?) {
        var loggedText = "\n[After Throwing Thread] : ${Thread.currentThread().id}\n"

        try {
            val errorLogMdc = putExceptionMdc(returnValue)
            loggedText += "\n[Error Metadata] httpStatus : ${errorLogMdc.httpStatus ?: "unknown"} || uriPattern : ${errorLogMdc.uriPattern ?: "unknown"}\n"

            if (joinPoint.target.javaClass == GlobalExceptionHandler::class.java) {
                if (returnValue is ResponseEntity<*>) {
                    when (val body = returnValue.body) {
                        is ApiResponse<*> -> {
                            val formattedErrorMessages = body.error?.errorMessages?.let { messages ->
                                messages.entries.joinToString("\n") { (field, message) -> "    - $field: $message" }
                            } ?: "No error messages"

                            loggedText += String.format(
                                "[After - Error Response]\n message : %s || \n errorCode : %s || \n errorMessage : %s || \n errorMessages : \n%s || \n cause : %s || \n stackTrace : %s",
                                body.message ?: "No error message",
                                body.error?.errorCode ?: "No error code",
                                body.error?.errorMessage ?: "No error message",
                                formattedErrorMessages,
                                body.cause ?: "No cause",
                                body.stackTrace ?: "No stackTrace",
                            )
                        }
                        else -> {
                            loggedText += "[After - Error Response]\n body : $body"
                        }
                    }
                } else {
                    loggedText += "Wrong Global ExceptionHandler return type detected"
                }
            }
        } catch (ex: Exception) {
            loggedText += "\n[Error during the errorLogging] : ${ex.message}"
        }

        // 발생한 객체 및 메소드
        try {
            loggedText += "\n[Location] : ${joinPoint.target.javaClass.simpleName} ${joinPoint.signature.name}"
        } catch (ex: Exception) {
            loggedText += "\n[Error during the finalStage] : ${ex.message}"
        }

        globalExceptionErrorLogger.error("${RequestInfoDistiller().getTextSafely()}$loggedText|||\n")
    }

    private fun putControllerMdc(result: Any?, durationMs: Long): String? {
        return try {
            val attrs = RequestContextHolder.getRequestAttributes() as? ServletRequestAttributes ?: return null
            val request = attrs.request
            val uriPattern = (request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE) as? String)
                ?: request.requestURI
                ?: return null

            val httpStatus = when (result) {
                is ResponseEntity<*> -> result.statusCode.value()
                else -> attrs.response?.status ?: 200
            }

            MDC.put(MdcLoggingFilter.MDC_URI_PATTERN, uriPattern)
            MDC.put(MdcLoggingFilter.MDC_HTTP_STATUS, httpStatus.toString())
            MDC.put(MdcLoggingFilter.MDC_DURATION_MS, durationMs.toString())
            uriPattern
        } catch (_: Exception) {
            // 로깅 부가 정보 수집 실패는 비즈니스 응답에 영향 주지 않는다.
            null
        }
    }

    private fun putExceptionMdc(returnValue: Any?): ErrorLogMdc {
        return try {
            val uriPattern = putControllerMdc(returnValue, 0)
            val responseEntity = returnValue as? ResponseEntity<*>
                ?: return ErrorLogMdc(
                    httpStatus = MDC.get(MdcLoggingFilter.MDC_HTTP_STATUS),
                    uriPattern = uriPattern,
                )
            val httpStatus = responseEntity.statusCode.value().toString()
            MDC.put(MdcLoggingFilter.MDC_HTTP_STATUS, httpStatus)

            (responseEntity.body as? ApiResponse<*>)?.let { body ->
                putErrorMdc(body.error?.errorCode, body.error?.errorMessage)
            }
            ErrorLogMdc(httpStatus = httpStatus, uriPattern = uriPattern)
        } catch (_: Exception) {
            // 예외 로그용 MDC 구성 실패는 기존 메시지 로깅으로 보완한다.
            ErrorLogMdc(
                httpStatus = MDC.get(MdcLoggingFilter.MDC_HTTP_STATUS),
                uriPattern = MDC.get(MdcLoggingFilter.MDC_URI_PATTERN),
            )
        }
    }

    private fun putErrorMdc(errorCode: Any?, errorMessage: String?) {
        val errorCodeText = errorCode?.toString()
        if (!errorCodeText.isNullOrBlank()) {
            MDC.put(MdcLoggingFilter.MDC_ERROR_CODE, errorCodeText)
        }
        if (!errorMessage.isNullOrBlank()) {
            MDC.put(MdcLoggingFilter.MDC_ERROR_MESSAGE, errorMessage)
        }
    }

    private data class ErrorLogMdc(
        val httpStatus: String?,
        val uriPattern: String?,
    )
}
