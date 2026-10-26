package com.mooncademy.application.config.security

import com.mooncademy.application.module.auth.exception.AuthException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.security.web.access.AccessDeniedHandler
import org.springframework.stereotype.Component
import org.springframework.web.servlet.HandlerExceptionResolver

/**
 * Security 필터 체인의 401/403 을 GlobalExceptionHandler으로 넘긴다.
 */
@Component
class SecurityErrorHandler(
    @Qualifier("handlerExceptionResolver")
    private val handlerExceptionResolver: HandlerExceptionResolver,
) : AuthenticationEntryPoint, AccessDeniedHandler {

    // 401: 토큰이 없거나 무효·만료인 채로 client/admin 경로를 호출함 (AuthenticationEntryPoint)
    override fun commence(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authException: AuthenticationException,
    ) {
        val exception = AuthException.UnauthorizedException(cause = authException)
        handlerExceptionResolver.resolveException(request, response, null, exception)
    }

    // 403: 로그인은 했지만 권한이 없음. 예: USER 가 admin 경로를 호출 (AccessDeniedHandler)
    override fun handle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        accessDeniedException: AccessDeniedException,
    ) {
        val exception = AuthException.ForbiddenException(cause = accessDeniedException)
        handlerExceptionResolver.resolveException(request, response, null, exception)
    }
}
