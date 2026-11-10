package com.mooncademy.application.config.web

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpHeaders
import org.springframework.web.filter.CharacterEncodingFilter
import org.springframework.web.servlet.config.annotation.CorsRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

/**
 * CORS / 인코딩 등 웹 공통 설정.
 * Spring Security 를 붙이면 CORS 는 SecurityConfig 의 CorsConfigurationSource 로 옮긴다 (Security 필터가 먼저 타기 때문).
 */
@Configuration
class WebConfig(
    @Value("\${cors.allowed-origins}")
    private val corsAllowedOrigins: String,
) : WebMvcConfigurer {

    override fun addCorsMappings(registry: CorsRegistry) {
        registry.addMapping("/**")
            // credentials(쿠키) 요청을 허용하므로 `*` 대신 실제 프론트 origin 만 허용한다. 패턴(`https://*.ngrok-free.app`)도 쓸 수 있다.
            .allowedOriginPatterns(*parseCorsAllowedOrigins().toTypedArray())
            .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
            .allowedHeaders("*")
            .exposedHeaders(HttpHeaders.CONTENT_DISPOSITION) // 파일 다운로드명 헤더 노출
            .allowCredentials(true)
            .maxAge(3600L) // 프리플라이트 캐시 1시간
    }

    private fun parseCorsAllowedOrigins(): List<String> =
        corsAllowedOrigins
            .split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }

    @Bean
    fun characterEncodingFilter(): CharacterEncodingFilter {
        val filter = CharacterEncodingFilter()
        filter.encoding = "UTF-8"
        filter.setForceEncoding(true)
        return filter
    }
}
