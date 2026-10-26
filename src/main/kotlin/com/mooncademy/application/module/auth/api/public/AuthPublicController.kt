package com.mooncademy.application.module.auth.api.public

import com.mooncademy.application.module.auth.dto.LoginRequest
import com.mooncademy.application.module.auth.dto.LoginResponse
import com.mooncademy.application.module.auth.dto.SignupRequest
import com.mooncademy.application.module.auth.dto.SignupResponse
import com.mooncademy.application.module.auth.message.AuthMessage
import com.mooncademy.application.module.auth.service.AuthService
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/public/auth")
@Validated
class AuthPublicController(
    private val authService: AuthService,
) {
    @PostMapping("/signup")
    fun signup(@Valid @RequestBody request: SignupRequest): ResponseEntity<ApiResponse<SignupResponse>> =
        ApiResponseUtil.createSuccess(data = authService.signup(request), message = AuthMessage.SIGNUP_SUCCESS)

    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<ApiResponse<LoginResponse>> =
        ApiResponseUtil.success(message = AuthMessage.LOGIN_SUCCESS, data = authService.login(request))
}
