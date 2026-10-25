package com.mooncademy.application.util

import jakarta.servlet.http.HttpServletRequest

/**
 * 요청의 실제 클라이언트 IP 를 추출하는 유틸리티.
 * X-Forwarded-For 헤더가 있을 경우 첫번째 값(최초 클라이언트)을 사용하고, 없으면 X-Real-IP, 그마저 없으면 request.remoteAddr 사용
 */
object ClientIpUtils {
    fun resolveClientIp(request: HttpServletRequest): String {
        val forwardedFor = request.getHeader("X-Forwarded-For")
        if (!forwardedFor.isNullOrBlank()) {
            return forwardedFor.split(",").first().trim()
        }

        val realIp = request.getHeader("X-Real-IP")
        if (!realIp.isNullOrBlank()) {
            return realIp.trim()
        }

        return request.remoteAddr ?: "unknown"
    }
}
