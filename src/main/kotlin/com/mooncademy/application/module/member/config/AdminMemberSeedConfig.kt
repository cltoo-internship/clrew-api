package com.mooncademy.application.module.member.config

import com.mooncademy.application.config.response.error.DirectLogger
import com.mooncademy.application.module.member.entity.Member
import com.mooncademy.application.module.member.enums.MemberRole
import com.mooncademy.application.module.member.exception.MemberException
import com.mooncademy.application.module.member.repository.MemberRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.ApplicationRunner
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.crypto.password.PasswordEncoder

/**
 * app.admin-seed.email 이 있으면 기동 시 그 이메일을 관리자로 맞춘다.
 * - local 은 application.yml 기본값으로, 그 외 환경은 APP_ADMINSEED_EMAIL/PASSWORD/NAME 환경변수로 켠다 (scripts/deploy-cloudrun.sh).
 * - 활성 회원이 없으면 password 로 새로 만들고, 이미 가입한 회원이면 role 만 ADMIN 으로 올린다 (비밀번호는 건드리지 않는다).
 */
@Configuration
@ConditionalOnProperty(prefix = "app.admin-seed", name = ["email"])
class AdminMemberSeedConfig {
    @Bean
    fun adminMemberSeeder(
        memberRepository: MemberRepository,
        passwordEncoder: PasswordEncoder,
        @Value("\${app.admin-seed.email}") email: String,
        @Value("\${app.admin-seed.password:}") password: String,
        @Value("\${app.admin-seed.name:관리자}") name: String,
    ) = ApplicationRunner {
        val member = memberRepository.findActiveMemberByEmail(email)
        if (member != null) {
            if (member.role != MemberRole.ADMIN) {
                member.role = MemberRole.ADMIN
                memberRepository.saveMember(member)
                DirectLogger.logNonThrowingInfo("기존 회원을 관리자로 올렸습니다: $email")
            }
            return@ApplicationRunner
        }

        if (password.isBlank()) {
            DirectLogger.logNonThrowingWarn("app.admin-seed.password 가 없어 관리자 계정을 만들지 않습니다: $email")
            return@ApplicationRunner
        }

        // Cloud Run 인스턴스 1번·2번이 동시에 기동해 둘 다 "회원 없음"을 본 뒤 insert → 1번 커밋, 2번은 uq_member_email/uq_member_name 위반으로 여기서 건너뛴다.
        try {
            memberRepository.saveMember(
                Member(
                    email = email,
                    password = passwordEncoder.encode(password),
                    name = name,
                    role = MemberRole.ADMIN,
                ),
            )
            DirectLogger.logNonThrowingInfo("관리자 계정을 만들었습니다: $email")
        } catch (e: MemberException) {
            DirectLogger.logNonThrowingWarn("관리자 계정을 만들지 못해 시드를 건너뜁니다: $email", e)
        }
    }
}
