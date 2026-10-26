package com.mooncademy.application.module.auth.service

import com.mooncademy.application.config.logger.filter.MdcLoggingFilter
import com.mooncademy.application.module.auth.dto.AuthenticatedMember
import com.mooncademy.application.module.member.enums.MemberRole
import org.slf4j.MDC
import org.springframework.core.convert.converter.Converter
import org.springframework.security.authentication.AbstractAuthenticationToken
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException
import org.springframework.stereotype.Component

@Component
class JwtToAuthenticatedMemberConverter : Converter<Jwt, AbstractAuthenticationToken> {

    override fun convert(source: Jwt): AbstractAuthenticationToken {
        val memberId = source.subject?.toLongOrNull()
        val role = MemberRole.entries.find { it.name == source.getClaimAsString(AccessTokenIssuer.ROLE_CLAIM_NAME) }
        if (memberId == null || role == null) {
            throw InvalidBearerTokenException("access token 에 회원 id 또는 role 이 없습니다.")
        }

        MDC.put(MdcLoggingFilter.MDC_MEMBER_ID, memberId.toString())

        return UsernamePasswordAuthenticationToken.authenticated(
            AuthenticatedMember(memberId = memberId, role = role),
            source,
            listOf(SimpleGrantedAuthority("ROLE_${role.name}")),
        )
    }
}
