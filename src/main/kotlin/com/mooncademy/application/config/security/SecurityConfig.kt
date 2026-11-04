package com.mooncademy.application.config.security

import com.mooncademy.application.module.member.enums.MemberRole
import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.security.SecurityRequirement
import io.swagger.v3.oas.models.security.SecurityScheme
import jakarta.servlet.http.HttpServletRequest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.convert.converter.Converter
import org.springframework.security.authentication.AbstractAuthenticationToken
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.oauth2.core.OAuth2AuthenticationException
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.JwtException
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.util.matcher.AntPathRequestMatcher
import org.springframework.security.web.util.matcher.OrRequestMatcher

@Configuration
@EnableWebSecurity
class SecurityConfig(
    private val securityErrorHandler: SecurityErrorHandler,
    private val authenticatedMemberConverter: Converter<Jwt, AbstractAuthenticationToken>,
    private val jwtDecoder: JwtDecoder,
) {
    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http {
            csrf { disable() }
            httpBasic { disable() }
            formLogin { disable() }
            logout { disable() }
            cors { }
            sessionManagement { sessionCreationPolicy = SessionCreationPolicy.STATELESS }
            authorizeHttpRequests {
                authorize(ADMIN_PATH_PATTERN, hasRole(MemberRole.ADMIN.name))
                authorize(CLIENT_PATH_PATTERN, authenticated)
                authorize(anyRequest, permitAll)
            }
            oauth2ResourceServer {
                bearerTokenResolver = memberBearerTokenResolver()
                authenticationEntryPoint = securityErrorHandler
                accessDeniedHandler = securityErrorHandler
                jwt { jwtAuthenticationConverter = authenticatedMemberConverter }
            }
            exceptionHandling {
                authenticationEntryPoint = securityErrorHandler
                accessDeniedHandler = securityErrorHandler
            }
        }
        return http.build()
    }

    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    /**
     * client · admin 은 토큰을 그대로 넘겨 잘못되면 401 이 된다.
     * public 은 내 값(...ByMe)을 계산하려고 토큰을 읽되, 잘못되었거나 만료된 토큰은 비회원으로 처리한다.
     * public 에서도 그대로 넘기면 만료된 토큰을 가진 사용자가 공개 화면에서 401 을 받는다.
     */
    private fun memberBearerTokenResolver(): BearerTokenResolver {
        val defaultBearerTokenResolver = DefaultBearerTokenResolver()
        val protectedPathMatcher = OrRequestMatcher(
            AntPathRequestMatcher(ADMIN_PATH_PATTERN),
            AntPathRequestMatcher(CLIENT_PATH_PATTERN),
        )
        val publicPathMatcher = AntPathRequestMatcher(PUBLIC_PATH_PATTERN)

        return BearerTokenResolver { request ->
            when {
                protectedPathMatcher.matches(request) -> defaultBearerTokenResolver.resolve(request)
                publicPathMatcher.matches(request) -> resolveValidTokenOrNull(defaultBearerTokenResolver, request)
                else -> null
            }
        }
    }

    private fun resolveValidTokenOrNull(
        bearerTokenResolver: BearerTokenResolver,
        request: HttpServletRequest,
    ): String? =
        try {
            bearerTokenResolver.resolve(request)?.also { jwtDecoder.decode(it) }
        } catch (e: OAuth2AuthenticationException) {
            null
        } catch (e: JwtException) {
            null
        }

    @Bean
    fun openAPI(): OpenAPI =
        OpenAPI()
            .components(
                Components().addSecuritySchemes(
                    BEARER_AUTH,
                    SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT"),
                ),
            )
            .addSecurityItem(SecurityRequirement().addList(BEARER_AUTH))

    companion object {
        private const val BEARER_AUTH = "bearerAuth"
        private const val ADMIN_PATH_PATTERN = "/api/*/admin/**"
        private const val CLIENT_PATH_PATTERN = "/api/*/client/**"
        private const val PUBLIC_PATH_PATTERN = "/api/*/public/**"
    }
}
