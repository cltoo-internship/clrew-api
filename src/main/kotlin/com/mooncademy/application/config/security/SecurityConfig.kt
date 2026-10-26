package com.mooncademy.application.config.security

import com.mooncademy.application.module.member.enums.MemberRole
import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.security.SecurityRequirement
import io.swagger.v3.oas.models.security.SecurityScheme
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
import org.springframework.security.oauth2.jwt.Jwt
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
                bearerTokenResolver = protectedPathBearerTokenResolver()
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

    private fun protectedPathBearerTokenResolver(): BearerTokenResolver {
        val defaultBearerTokenResolver = DefaultBearerTokenResolver()
        val protectedPathMatcher = OrRequestMatcher(
            AntPathRequestMatcher(ADMIN_PATH_PATTERN),
            AntPathRequestMatcher(CLIENT_PATH_PATTERN),
        )
        return BearerTokenResolver { request ->
            if (protectedPathMatcher.matches(request)) defaultBearerTokenResolver.resolve(request) else null
        }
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
    }
}
