package com.mooncademy.application.config.security

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "app.jwt")
data class JwtProperties(
    val secret: String,
    val accessTokenExpirationSeconds: Long,
) {
    init {
        require(accessTokenExpirationSeconds > 0) { "app.jwt.access-token-expiration-seconds 는 0보다 커야 합니다." }
    }
}
