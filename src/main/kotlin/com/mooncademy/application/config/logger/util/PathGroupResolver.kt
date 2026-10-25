package com.mooncademy.application.config.logger.util

/**
 * URI 를 bounded 한 pathGroup / serviceDomain 값으로 매핑.
 *
 * pathGroup 은 로그 집계 키로 쓰이므로 값의 종류(cardinality)를 통제해야 한다. 모든 URI 는 미리 정의된 분류로 수렴시키고
 * 미매칭은 "other". 새 도메인을 추가하면 여기 분기도 함께 추가한다.
 *
 * URL 규칙: /api/v{n}/{public|client|admin}/{도메인 복수형}/...
 *   - public : 인증 없이 누구나 (헬스체크, 목록 조회 등)
 *   - client : 로그인 사용자 (인증을 붙일 때 사용)
 *   - admin  : 관리자
 */
object PathGroupResolver {

    fun resolvePathGroup(uri: String): String {
        if (uri.isBlank()) return "other"

        return when {
            uri.contains("/admin/") -> "admin"
            uri.contains("/public/") -> "public"
            uri.contains("/client/") -> "client"
            uri.startsWith("/api/") -> "api_etc"

            uri.startsWith("/actuator") -> "actuator"
            uri.startsWith("/swagger") -> "swagger"
            uri.startsWith("/v3/api-docs") -> "swagger"

            else -> "other"
        }
    }

    fun resolveServiceDomain(uri: String): String {
        if (uri.isBlank()) return "unknown"

        return when {
            uri.contains("/admin/") -> "admin"
            uri.startsWith("/api/") -> "api"
            else -> "platform"
        }
    }
}
