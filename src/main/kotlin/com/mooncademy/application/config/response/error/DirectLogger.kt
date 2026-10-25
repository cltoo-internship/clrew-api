package com.mooncademy.application.config.response.error

import com.mooncademy.application.config.logger.util.ExceptionDistiller
import com.mooncademy.application.config.logger.util.RequestInfoDistiller
import org.slf4j.LoggerFactory
import org.springframework.core.NestedExceptionUtils
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.ResponseEntity
import org.springframework.web.client.RestClientResponseException
import java.nio.charset.StandardCharsets

/**
 * throw 하지 않고 기록만 남겨야 하는 곳(catch 후 계속 진행, 외부 API 호출 전후 등)에서 쓰는 로거.
 * 서비스 코드에 log.info/log.error 를 직접 쓰지 말고 이걸 쓴다. 요청 정보(RequestInfoDistiller)가 자동으로 붙는다.
 *  - logNonThrowingError / Warn / Info → nonThrowingErrorLogger (non-throwing-error.log)
 *  - logRestTemplateBefore / After / Error → restTemplateDirectLogger (rest-template-direct.log)
 */
object DirectLogger {

    private val nonThrowingErrorLogger = LoggerFactory.getLogger("nonThrowingErrorLogger")
    private val restTemplateDirectLogger = LoggerFactory.getLogger("restTemplateDirectLogger")

    // message 또는 ex 가 null 일 수 있으므로 안전하게 처리
    fun logNonThrowingError(message: String?, ex: Throwable?) {
        try {
            // 패턴에 %throwable 이 없어 스택이 출력되지 않으므로 메시지에 포함
            nonThrowingErrorLogger.error(buildNonThrowingMessage("NonThrowingError", message, ex))
        } catch (e: Exception) {
            nonThrowingErrorLogger.error(e.message, e)
        }
    }

    // throw 하지 않고 정보만 남기는 케이스 (INFO 레벨). 오류가 아니므로 exception 없이 메시지만 기록한다.
    fun logNonThrowingInfo(message: String?) {
        try {
            nonThrowingErrorLogger.info(buildNonThrowingMessage("NonThrowingInfo", message, null))
        } catch (e: Exception) {
            nonThrowingErrorLogger.info(e.message)
        }
    }

    // throw 하지 않고 경고만 남기는 케이스 (WARN 레벨). 필요 시 exception 을 함께 남길 수 있다.
    fun logNonThrowingWarn(message: String?, ex: Throwable? = null) {
        try {
            nonThrowingErrorLogger.warn(buildNonThrowingMessage("NonThrowingWarn", message, ex))
        } catch (e: Exception) {
            nonThrowingErrorLogger.warn(e.message)
        }
    }

    // NonThrowing 계열 로그 메시지 공통 포맷 (요청 정보 + 메시지 + 선택적 exception 상세)
    private fun buildNonThrowingMessage(tag: String, message: String?, ex: Throwable?): String {
        val text = RequestInfoDistiller().getTextSafely()
        return buildString {
            append("[$tag] \n")
            append(text)
            append('\n')
            append("[Message] ")
            append(message ?: "null")
            if (ex != null) {
                append('\n')
                append("[Exception] ")
                append(ex.javaClass.name)
                append(" : ")
                append(ex.message ?: "")
                val rootCause = NestedExceptionUtils.getMostSpecificCause(ex)
                if (rootCause !== ex) {
                    append('\n')
                    append("[Root Cause] ")
                    append(rootCause.javaClass.name)
                    append(" : ")
                    append(rootCause.message ?: "")
                    rootCause.stackTrace.firstOrNull()?.let {
                        append('\n')
                        append("[Root Cause At] ")
                        append(it.toString())
                    }
                }
                append('\n')
                append("[Full StackTrace]\n")
                append(ExceptionDistiller.getEssentialStackTrace(ex))
            }
        }
    }

    fun logRestTemplateBefore(method: HttpMethod, url: String, headers: HttpHeaders?, body: Any?) {
        try {
            val message = buildString {
                append("[RestTemplate - Before] ")
                append(method.name())
                append(' ')
                append(url)
                append('\n')
                append(RequestInfoDistiller().getTextSafely())
                append('\n')
                append("[Headers]\n")
                append(headersToPrintable(headers))
                append('\n')
                append("[Body]\n")
                append(bodyToPrintable(body))
            }
            restTemplateDirectLogger.info(message)
        } catch (e: Exception) {
            // rest-template-direct appender 는 INFO 레벨만 허용 → 메시지에 예외 포함
            restTemplateDirectLogger.info("[RestTemplate - Before - LoggingError] ${e.message}")
        }
    }

    fun logRestTemplateAfter(response: ResponseEntity<*>?) {
        try {
            val message = buildString {
                append("[RestTemplate - After] status=")
                append(response?.statusCode?.value() ?: -1)
                append('\n')
                append(RequestInfoDistiller().getTextSafely())
                append('\n')
                append("[Headers]\n")
                append(headersToPrintable(response?.headers))
                append('\n')
                append("[Body]\n")
                append(bodyToPrintable(response?.body))
            }
            restTemplateDirectLogger.info(message)
        } catch (e: Exception) {
            restTemplateDirectLogger.info("[RestTemplate - After - LoggingError] ${e.message}")
        }
    }

    fun logRestTemplateError(method: HttpMethod, url: String, headers: HttpHeaders?, body: Any?, ex: Throwable) {
        try {
            val errorDetail = buildString {
                append(ex.javaClass.name)
                append(" : ")
                append(ex.message ?: "")
                // RestClientResponseException 이면 response 정보 추가
                if (ex is RestClientResponseException) {
                    append("\n[Remote Status] ")
                    append(ex.statusCode.value())
                    append(" ")
                    append(ex.statusText)
                    val textBody = String(ex.responseBodyAsByteArray, StandardCharsets.UTF_8)
                    append("\n[Remote Body]\n")
                    append(truncateForLog(textBody))
                }
                val rootCause = NestedExceptionUtils.getMostSpecificCause(ex)
                if (rootCause !== ex) {
                    append("\n[Root Cause] ")
                    append(rootCause.javaClass.name)
                    append(" : ")
                    append(rootCause.message ?: "")
                    rootCause.stackTrace.firstOrNull()?.let {
                        append("\n[Root Cause At] ")
                        append(it.toString())
                    }
                }
                append("\n[Full StackTrace]\n")
                append(ExceptionDistiller.getEssentialStackTrace(ex))
            }

            val message = buildString {
                append("[RestTemplate - Error] ")
                append(method.name())
                append(' ')
                append(url)
                append('\n')
                append(RequestInfoDistiller().getTextSafely())
                append('\n')
                append("[Headers]\n")
                append(headersToPrintable(headers))
                append('\n')
                append("[Body]\n")
                append(bodyToPrintable(body))
                append('\n')
                append("[Exception]\n")
                append(errorDetail)
            }
            // INFO 레벨만 허용되므로 info 로 기록
            restTemplateDirectLogger.info(message)
        } catch (e: Exception) {
            restTemplateDirectLogger.info("[RestTemplate - Error - LoggingError] ${e.message}")
        }
    }

    private fun headersToPrintable(headers: HttpHeaders?): String {
        if (headers == null || headers.isEmpty()) return "(none)"
        return headers.entries.joinToString("\n") { (key, values) ->
            val printable = when (key.lowercase()) {
                "authorization" -> values.map { maskBearerToken(it) }
                else -> values
            }
            "$key: ${printable.joinToString(", ")}"
        }
    }

    private fun bodyToPrintable(body: Any?): String {
        return try {
            val raw = when (body) {
                null -> "null"
                is ByteArray -> String(body, StandardCharsets.UTF_8)
                else -> body.toString()
            }
            truncateForLog(raw)
        } catch (e: Exception) {
            "<body-to-string error: ${e.message}>"
        }
    }

    private fun truncateForLog(text: String, max: Int = 5000): String =
        if (text.length <= max) text else text.substring(0, max) + "... (truncated)"

    private fun maskBearerToken(value: String): String {
        val trimmed = value.trim()
        if (!trimmed.lowercase().startsWith("bearer ")) return "***"
        val token = trimmed.substringAfter(" ", "")
        if (token.isEmpty()) return "Bearer ***"
        return "Bearer ${token.take(6)}***"
    }
}
