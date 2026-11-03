package com.mooncademy.application.module.auth.service

import com.mooncademy.application.module.auth.dto.LoginRequest
import com.mooncademy.application.module.auth.dto.LoginResponse
import com.mooncademy.application.module.auth.dto.SignupRequest
import com.mooncademy.application.module.auth.dto.SignupResponse
import com.mooncademy.application.module.auth.exception.AuthException
import com.mooncademy.application.module.member.bo.MemberBo
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AuthService(
    private val memberBo: MemberBo,
    private val passwordEncoder: PasswordEncoder,
    private val accessTokenIssuer: AccessTokenIssuer,
) {
    @Transactional
    fun signup(request: SignupRequest): SignupResponse {
        val memberId = memberBo.createMember(
            email = request.email,
            encodedPassword = passwordEncoder.encode(request.password),
            name = request.name.trim(),
            marketingAgreed = request.marketingAgreed,
        )
        return SignupResponse(memberId = memberId)
    }

    @Transactional(readOnly = true)
    fun login(request: LoginRequest): LoginResponse {
        val memberCredential = memberBo.findActiveMemberCredentialByEmail(request.email)
            ?.takeIf { passwordEncoder.matches(request.password, it.password) }
            ?: throw AuthException.LoginFailedException()

        return LoginResponse(
            accessToken = accessTokenIssuer.issueAccessToken(memberCredential.id, memberCredential.role),
            expiresIn = accessTokenIssuer.accessTokenExpirationSeconds,
        )
    }
}
