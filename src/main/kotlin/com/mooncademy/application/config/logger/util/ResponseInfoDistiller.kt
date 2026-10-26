package com.mooncademy.application.config.logger.util

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.node.ObjectNode
import org.springframework.core.io.Resource
import org.springframework.http.ResponseEntity
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody

/*
 *   RequestInfoDistiller 와 동일한 컨셉의 Response 전용 Distiller.
 *   - 로깅 유틸이므로 절대 throw 하지 않고, 가능한 범위에서 문자열로만 반환한다.
 *   - 실제 로깅(info/error)은 ApiLoggingAspect 쪽에서 수행한다.
 */
class ResponseInfoDistiller {

    // ObjectMapper 는 스레드 안전하고 생성 비용(모듈 스캔, 직렬화기 캐시)이 커서 요청마다 만들지 않는다.
    private val objectMapper: ObjectMapper = SHARED_OBJECT_MAPPER

    fun getTextSafely(result: Any?, uriPattern: String? = null): String {
        return try {
            "\n[After - Response]\n${distillResponse(result, uriPattern)}\n"
        } catch (ex: Exception) {
            "\n[After - Response]\n<distill-error: ${ex.message}>\n"
        }
    }

    private fun distillResponse(result: Any?, uriPattern: String?): String {
        if (result == null) return "null"
        val skipBodyLogging = shouldSkipBodyLogging(uriPattern)

        if (result is ResponseEntity<*>) {
            val status = result.statusCode.value()
            val contentType = result.headers.contentType?.toString() ?: ""
            val contentDisposition = result.headers["Content-Disposition"]?.joinToString(", ") ?: ""
            val body = result.body

            if (skipBodyLogging) {
                return "status=$status; contentType=$contentType; body=<skipped by policy>"
            }

            // 파일/스트리밍/바이너리는 본문을 건드리지 않는다(부작용 방지)
            if (looksLikeFileOrStreaming(body, contentType, contentDisposition)) {
                return "status=$status; contentType=$contentType; contentDisposition=$contentDisposition; body=<skipped>"
            }

            val responseBody = maskAndTruncate(toJsonOrStringSafely(body))
            return "status=$status; contentType=$contentType; body=$responseBody"
        }

        if (skipBodyLogging) {
            return "body=<skipped by policy>"
        }

        return maskAndTruncate(toJsonOrStringSafely(result))
    }

    /*
    *   마스킹은 JSON 전체를 파싱해 다시 쓰므로, 어차피 잘려 나갈 큰 본문(목록 응답 등)은 먼저 자른다.
    *   잘린 문자열은 유효한 JSON 이 아니라 마스킹이 그대로 통과하지만, 마스킹 대상 필드는 최상위 키 기준이고
    *   응답 봉투(status/message/data)의 최상위에는 민감 필드가 없어 결과가 달라지지 않는다.
    * */
    private fun maskAndTruncate(text: String): String {
        if (text.length > MAX_BODY_LOG_LENGTH) {
            return truncate(text)
        }
        return truncate(maskSensitiveFieldsIfJson(text))
    }

    private fun shouldSkipBodyLogging(uriPattern: String?): Boolean {
        val normalizedUriPattern = normalizePath(uriPattern)
        return BODY_LOGGING_SKIP_PATHS.any { path ->
            normalizedUriPattern == path || normalizedUriPattern.endsWith(path)
        }
    }

    private fun normalizePath(path: String?): String {
        if (path.isNullOrBlank()) return ""
        val normalized = path.trim()
        return if (normalized.length > 1) normalized.trimEnd('/') else normalized
    }

    private fun looksLikeFileOrStreaming(body: Any?, contentType: String, contentDisposition: String): Boolean {
        if (contentDisposition.isNotBlank()) return true

        val isBinaryOrStreaming = body is ByteArray || body is Resource || body is StreamingResponseBody
        val isJson = contentType.contains("application/json", ignoreCase = true) || contentType.contains("+json", ignoreCase = true)

        return isBinaryOrStreaming && !isJson
    }

    private fun toJsonOrStringSafely(value: Any?): String {
        return try {
            when (value) {
                null -> "null"
                is String -> value
                else -> objectMapper.writeValueAsString(value)
            }
        } catch (_: Exception) {
            value?.toString() ?: "null"
        }
    }

    private fun maskSensitiveFieldsIfJson(text: String): String {
        return try {
            val rootNode = objectMapper.readTree(text)
            if (rootNode is ObjectNode) {
                RequestInfoDistiller.NO_LOGGING_PARAMS.forEach { param ->
                    if (rootNode.has(param)) {
                        rootNode.put(param, "***MASKED***")
                    }
                }
                objectMapper.writeValueAsString(rootNode)
            } else {
                text
            }
        } catch (_: Exception) {
            text
        }
    }

    private fun truncate(text: String, max: Int = MAX_BODY_LOG_LENGTH): String =
        if (text.length <= max) text else text.substring(0, max) + "... (truncated)"

    companion object {
        private const val MAX_BODY_LOG_LENGTH = 5000
        private val SHARED_OBJECT_MAPPER: ObjectMapper = ObjectMapper().findAndRegisterModules()

        // 성공 응답 본문을 남기지 않는 경로 (best-matching URI 패턴의 끝부분으로 비교).
        // 트래픽이 몰리는 GET(페이지마다 호출되는 내 정보, 정적 목록 등)은 본문이 크거나 반복적이라 디버깅 가치가 없는데
        // 직렬화·파싱·동기 파일 쓰기 비용만 드니 여기에 등록한다. 예: "/members/me", "/notifications/unread-count"
        val BODY_LOGGING_SKIP_PATHS: Set<String> = setOf(
            "/healths",
            "/auth/login",
        )
    }
}
