package com.mooncademy.application.config.logger.util

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.node.ObjectNode
import com.mooncademy.application.config.logger.filter.MdcLoggingFilter
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.Part
import org.slf4j.MDC
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes
import org.springframework.web.servlet.HandlerMapping
import org.springframework.web.util.ContentCachingRequestWrapper
import java.io.UnsupportedEncodingException

/*
*   현재 요청의 메서드/URI/헤더/IP/파라미터/바디를 로그용 문자열로 만든다.
*   - 함수명에 Safe 를 붙인 것은 Exception 을 throw 하지 않고 계속 정상 동작한다는 뜻이다.
*     비즈니스 로직과 관계없는 로깅을 하다가 사용자에게 오류를 보여줄 필요는 없기 때문.
*   - 민감 필드(NO_LOGGING_PARAMS)는 파라미터/JSON 최상위 필드에서 마스킹한다.
* */
class RequestInfoDistiller {

    // 로깅 중에 Exception 이 발생하면 안되므로, 보수적으로 진행.
    fun getTextSafely(): String {
        var loggedText = "\n[Before - Thread] : ${Thread.currentThread().id}\n"

        try {
            loggedText += distillRequest()
        } catch (ex: Exception) {
            loggedText += "[Before - Error during the requestLogging] : ${ex.message}"
        }

        return loggedText
    }

    private fun paramMapToString(paramMap: Map<String, Array<String>>): String {
        return paramMap.entries.joinToString(", ") { entry ->
            if (!checkIfNoLoggingParam(entry.key)) {
                "${entry.key} -> (${entry.value.joinToString(",")})"
            } else {
                ""
            }
        }.trim()
    }

    private fun checkIfNoLoggingParam(key: String): Boolean = NO_LOGGING_PARAMS.contains(key)

    private fun getBodyFromRequestSafely(request: HttpServletRequest): String {
        return try {
            if (request is ContentCachingRequestWrapper) {
                val bodyString = String(request.contentAsByteArray, charset(request.characterEncoding ?: "UTF-8"))
                if (isJsonContent(request.contentType)) {
                    maskSensitiveFieldsInJson(bodyString)
                } else {
                    bodyString
                }
            } else {
                "Cannot retrieve request body after reading"
            }
        } catch (e: UnsupportedEncodingException) {
            "Error encoding request body: ${e.message}"
        }
    }

    private fun isJsonContent(contentType: String?): Boolean =
        contentType?.lowercase()?.contains("application/json") == true

    private fun distillRequest(): String {
        val request = (RequestContextHolder.currentRequestAttributes() as ServletRequestAttributes).request

        val paramMap = request.parameterMap
        val params = if (paramMap.isNotEmpty()) " [${paramMapToString(paramMap)}]" else ""

        val headerNames = request.headerNames
        val headers = StringBuilder()
        while (headerNames.hasMoreElements()) {
            val headerName = headerNames.nextElement()
            val headerValue = request.getHeader(headerName)
            if (headerName.lowercase() in LOGGED_HEADERS) {
                headers.append("$headerName: $headerValue\n")
            }
        }

        val headerText = headers.toString()
        val remoteIps = getRemoteIps(request)

        val body = try {
            getBodyFromRequestSafely(request)
        } catch (e: Exception) {
            "Exception while body is parsed ${e.message}"
        }

        // Multipart: JSON 파트 내용은 출력, 파일 파트는 메타만 출력 (파일 내용 출력 금지)
        val multipartLog = try {
            val ct = request.contentType ?: ""
            if (ct.lowercase().startsWith("multipart/")) {
                val parts = try { request.parts } catch (e: Exception) { emptyList<Part>() }
                if (parts.isNotEmpty()) {
                    val sb = StringBuilder()
                    sb.append("[Before - Request - Multipart]\n")
                    parts.forEach { part ->
                        val contentTypeLower = (part.contentType ?: "").lowercase()
                        val isJson = contentTypeLower.contains("application/json") || contentTypeLower.endsWith("+json")
                        val isDataJson = part.name.equals("data", ignoreCase = true) && isJson

                        if (isDataJson || isJson) {
                            val content = readPartAsString(part, request.characterEncoding)
                            val maskedContent = if (isDataJson) maskSensitiveFieldsInJson(content) else content
                            sb.append("part=").append(part.name)
                                .append("; contentType=").append(part.contentType ?: "")
                                .append("; size=").append(part.size)
                                .append("; content=").append(truncate(maskedContent))
                                .append('\n')
                        } else if (part.submittedFileName != null) {
                            sb.append("file=").append(part.name)
                                .append("; filename=").append(part.submittedFileName ?: "")
                                .append("; size=").append(part.size)
                                .append("; contentType=").append(part.contentType ?: "")
                                .append('\n')
                        } else if (!checkIfNoLoggingParam(part.name)) {
                            sb.append("part=").append(part.name)
                                .append("; contentType=").append(part.contentType ?: "")
                                .append("; size=").append(part.size)
                                .append('\n')
                        }
                    }
                    sb.toString()
                } else {
                    "[Before - Request - Multipart] (no parts)"
                }
            } else {
                ""
            }
        } catch (e: Exception) {
            "[Before - Request - Multipart LoggingError] ${e.message}"
        }

        putRequestMdc(request, remoteIps)

        return String.format(
            "[Before - Request] \n%s, %s \n[Before - Request - Headers] \n%s[Before - Request - IP] \n%s\n[Before - Request - Params] \n%s\n[Before - Request - Body] \n%s\n%s\n",
            request.method, request.requestURI, headerText, remoteIps, params, body, multipartLog,
        )
    }

    private fun putRequestMdc(
        request: HttpServletRequest,
        remoteIps: String,
    ) {
        MDC.put(MdcLoggingFilter.MDC_REQUEST_URI, request.requestURI ?: "")
        MDC.put(MdcLoggingFilter.MDC_REQUEST_IP, remoteIps)

        val uriPattern = (request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE) as? String)
            ?: request.requestURI
            ?: return
        MDC.put(MdcLoggingFilter.MDC_URI_PATTERN, uriPattern)
    }

    private fun readPartAsString(part: Part, charsetName: String?): String {
        return try {
            val bytes = part.inputStream.use { it.readAllBytes() }
            String(bytes, charset(charsetName ?: "UTF-8"))
        } catch (e: Exception) {
            "<part-to-string error: ${e.message}>"
        }
    }

    private fun maskSensitiveFieldsInJson(json: String): String {
        return try {
            val mapper = ObjectMapper()
            val rootNode = mapper.readTree(json)

            if (rootNode is ObjectNode) {
                // 최상위 레벨의 민감한 필드만 마스킹
                NO_LOGGING_PARAMS.forEach { param ->
                    if (rootNode.has(param)) {
                        rootNode.put(param, "***MASKED***")
                    }
                }
                mapper.writeValueAsString(rootNode)
            } else {
                json
            }
        } catch (e: Exception) {
            // JSON 파싱 실패 시 원본 반환
            json
        }
    }

    private fun truncate(text: String, max: Int = 5000): String =
        if (text.length <= max) text else text.substring(0, max) + "... (truncated)"

    private fun extractClientIpsFromForwarded(headerValue: String?): String? {
        if (headerValue.isNullOrBlank()) return null
        // X-Forwarded-For 형태: "client, proxy1, proxy2"
        val ips = headerValue.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        return if (ips.isEmpty()) null else ips.joinToString(" -> ")
    }

    private fun getRemoteIps(request: HttpServletRequest): String {
        val forwarded = extractClientIpsFromForwarded(request.getHeader("X-Forwarded-For"))
        val realIp = request.getHeader("X-Real-IP")
        val cfConnectingIp = request.getHeader("CF-Connecting-IP")
        val remoteAddr = request.remoteAddr

        val ipSources = listOfNotNull(
            forwarded?.takeIf { it.isNotBlank() }?.let { "X-Forwarded-For=$it" },
            realIp?.takeIf { it.isNotBlank() }?.let { "X-Real-IP=$it" },
            cfConnectingIp?.takeIf { it.isNotBlank() }?.let { "CF-Connecting-IP=$it" },
            remoteAddr?.takeIf { it.isNotBlank() }?.let { "remoteAddr=$it" },
        )

        return if (ipSources.isEmpty()) "unknown" else ipSources.joinToString(" | ")
    }

    companion object {
        // 요청/응답 로그에서 값을 가리는 필드 (파라미터 키, JSON 최상위 키, multipart 파트명)
        val NO_LOGGING_PARAMS = listOf("image", "password", "newPassword", "personalNumber", "passportNumber")
        private val LOGGED_HEADERS = setOf("user-agent", "authorization", "content-type", "content-length")
    }
}
