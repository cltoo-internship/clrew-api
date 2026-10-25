package com.mooncademy.application.config.logger.filter

import com.mooncademy.application.config.logger.util.PathGroupResolver
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.MDC
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.util.UUID

/**
 * 모든 HTTP 요청에 대해 MDC 를 주입하는 필터. (logback-spring.xml 의 패턴에서 %X{traceId} 등으로 파일 로그에 찍힌다)
 *
 * 주입 필드:
 *   - traceId       : X-Trace-Id 헤더 우선, 없으면 UUID 생성. 응답 헤더로도 돌려준다.
 *   - memberId      : 인증 필터가 request attribute(ATTR_MEMBER_ID)로 설정해 두면 넣는다. (인증을 붙일 때 사용)
 *   - httpMethod    : GET/POST/PUT/DELETE/PATCH
 *   - pathGroup     : URI prefix 기반 bounded 값 (PathGroupResolver)
 *   - serviceDomain : admin/api/platform
 *
 * 주입하지 않는 필드 (다른 단계에서 채움):
 *   - uriPattern / httpStatus / durationMs : 핸들러 매핑·응답 시점에만 알 수 있어 ApiLoggingAspect/GlobalExceptionHandler 가 채움
 *
 * 보안: Authorization, Cookie 등은 절대 MDC 에 넣지 않는다. finally 에서 MDC.clear() 로 스레드풀 재사용 시 누수 방지.
 *
 * 등록: 인증 필터가 없어 @Component + @Order 로 가장 먼저 타게 둔다.
 *       Spring Security 를 붙이면 @Component 를 떼고 SecurityConfig 에서 인증 필터 다음에 addFilterAfter 로 등록한다
 *       (memberId 를 인증 뒤에 읽어야 하기 때문).
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
class MdcLoggingFilter : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        try {
            val traceId = request.getHeader(HEADER_TRACE_ID).orEmpty().ifBlank { UUID.randomUUID().toString() }
            MDC.put(MDC_TRACE_ID, traceId)

            val memberId = request.getAttribute(ATTR_MEMBER_ID)
            if (memberId != null) {
                MDC.put(MDC_MEMBER_ID, memberId.toString())
            }

            MDC.put(MDC_HTTP_METHOD, request.method)

            val uri = request.requestURI ?: ""
            MDC.put(MDC_PATH_GROUP, PathGroupResolver.resolvePathGroup(uri))
            MDC.put(MDC_SERVICE_DOMAIN, PathGroupResolver.resolveServiceDomain(uri))

            // 응답에도 traceId 를 전파해 클라이언트/외부 시스템 추적 가능하게 함
            response.setHeader(HEADER_TRACE_ID, traceId)

            filterChain.doFilter(request, response)
        } finally {
            MDC.clear()
        }
    }

    /**
     * 정적/swagger/actuator 요청은 MDC 처리 제외 (불필요한 로그 노이즈 방지).
     */
    override fun shouldNotFilter(request: HttpServletRequest): Boolean {
        val uri = request.requestURI ?: return false
        return uri.startsWith("/swagger") ||
            uri.startsWith("/v3/api-docs") ||
            uri.startsWith("/actuator") ||
            uri.startsWith("/static") ||
            uri.startsWith("/resources") ||
            uri == "/error"
    }

    companion object {
        const val HEADER_TRACE_ID = "X-Trace-Id"
        const val ATTR_MEMBER_ID = "memberId"

        const val MDC_TRACE_ID = "traceId"
        const val MDC_MEMBER_ID = "memberId"
        const val MDC_HTTP_METHOD = "httpMethod"
        const val MDC_HTTP_STATUS = "httpStatus"
        const val MDC_URI_PATTERN = "uriPattern"
        const val MDC_PATH_GROUP = "pathGroup"
        const val MDC_SERVICE_DOMAIN = "serviceDomain"
        const val MDC_DURATION_MS = "durationMs"
        const val MDC_EXCEPTION_TYPE = "exceptionType"
        const val MDC_ERROR_CODE = "errorCode"
        const val MDC_ERROR_MESSAGE = "errorMessage"
        const val MDC_REQUEST_URI = "requestUri"
        const val MDC_REQUEST_IP = "requestIp"
    }
}
