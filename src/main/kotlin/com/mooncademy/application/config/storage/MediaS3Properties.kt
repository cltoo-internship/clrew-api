package com.mooncademy.application.config.storage

import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.Duration

@ConfigurationProperties(prefix = "app.media.s3")
data class MediaS3Properties(
    val bucket: String,
    val region: String,
    val accessUrlExpiration: Duration,
    val endpoint: String? = null,
    val accessKey: String? = null,
    val secretKey: String? = null,
    val publicEndpoint: String? = null,
) {
    init {
        require(accessUrlExpiration.isPositive) { "app.media.s3.access-url-expiration 은 0보다 커야 합니다." }
    }
}
