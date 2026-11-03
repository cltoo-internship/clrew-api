package com.mooncademy.application.module.auth.dto

import com.mooncademy.application.util.RegexPatterns
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

data class SignupRequest(
    @field:NotBlank(message = "이메일을 입력해주세요.")
    @field:Size(max = 100, message = "이메일은 100자 이하로 입력해주세요.")
    @field:Pattern(regexp = RegexPatterns.EMAIL_VALID, message = "이메일 형식이 올바르지 않습니다.")
    val email: String,

    @field:NotBlank(message = "비밀번호를 입력해주세요.")
    @field:Size(min = 8, max = 24, message = "비밀번호는 8자 이상 24자 이하로 입력해주세요.")
    val password: String,

    @field:NotBlank(message = "이름을 입력해주세요.")
    @field:Size(max = 33, message = "이름이 너무 깁니다.")
    val name: String,

    val marketingAgreed: Boolean = false,
)
