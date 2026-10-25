package com.mooncademy.application.config.logger

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import org.springframework.web.util.ContentCachingRequestWrapper

/**
 * 모든 요청을 ContentCachingRequestWrapper 로 감싸서, 이후 단계(Controller/Advice/AOP)에서
 * request body 를 안전하게 재참조할 수 있도록 보장한다. (RequestInfoDistiller 가 body 를 로깅할 수 있는 이유)
 * MdcLoggingFilter 바로 다음에 탄다.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
class GlobalContentCachingFilter : OncePerRequestFilter() {
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        val wrapped = request as? ContentCachingRequestWrapper ?: ContentCachingRequestWrapper(request)
        filterChain.doFilter(wrapped, response)
    }
}
