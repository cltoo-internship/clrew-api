package com.mooncademy.application.module.auth.service

import com.mooncademy.application.config.security.JwtProperties
import com.mooncademy.application.module.member.enums.MemberRole
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.stereotype.Component
import java.time.Instant

@Component
class AccessTokenIssuer(
    private val jwtEncoder: JwtEncoder,
    jwtProperties: JwtProperties,
) {
    val accessTokenExpirationSeconds: Long = jwtProperties.accessTokenExpirationSeconds

    fun issueAccessToken(memberId: Long, role: MemberRole): String {
        val issuedAt = Instant.now()
        val claims = JwtClaimsSet.builder()
            .subject(memberId.toString())
            .claim(ROLE_CLAIM_NAME, role.name)
            .issuedAt(issuedAt)
            .expiresAt(issuedAt.plusSeconds(accessTokenExpirationSeconds))
            .build()
        val header = JwsHeader.with(MacAlgorithm.HS256).build()

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).tokenValue
    }

    companion object {
        const val ROLE_CLAIM_NAME = "role"
    }
}
