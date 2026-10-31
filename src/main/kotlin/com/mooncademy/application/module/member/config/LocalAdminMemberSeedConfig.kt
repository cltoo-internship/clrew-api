package com.mooncademy.application.module.member.config

import com.mooncademy.application.config.response.error.DirectLogger
import com.mooncademy.application.module.member.entity.Member
import com.mooncademy.application.module.member.enums.MemberRole
import com.mooncademy.application.module.member.exception.MemberException
import com.mooncademy.application.module.member.repository.MemberRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.ApplicationRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.security.crypto.password.PasswordEncoder

@Configuration
@Profile("local")
class LocalAdminMemberSeedConfig {
    @Bean
    fun adminMemberSeeder(
        memberRepository: MemberRepository,
        passwordEncoder: PasswordEncoder,
        @Value("\${app.admin-seed.email}") email: String,
        @Value("\${app.admin-seed.password}") password: String,
        @Value("\${app.admin-seed.name}") name: String,
    ) = ApplicationRunner {
        if (memberRepository.existsMemberByEmail(email)) return@ApplicationRunner

        try {
            memberRepository.saveMember(
                Member(
                    email = email,
                    password = passwordEncoder.encode(password),
                    name = name,
                    role = MemberRole.ADMIN,
                ),
            )
            DirectLogger.logNonThrowingInfo("local 관리자 계정을 만들었습니다: $email")
        } catch (e: MemberException.MemberDuplicateEmailException) {
            DirectLogger.logNonThrowingWarn("local 관리자 계정이 이미 있어 시드를 건너뜁니다: $email", e)
        }
    }
}
