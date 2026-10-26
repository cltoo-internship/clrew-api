package com.mooncademy.application.module.auth.api.client

import com.mooncademy.application.config.response.error.DirectLogger
import com.mooncademy.application.module.auth.message.AuthMessage
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/client/auth")
@Validated
class AuthClientController {
    @PostMapping("/logout")
    fun logout(): ResponseEntity<ApiResponse<Nothing>> {
        DirectLogger.logNonThrowingWarn("logout 은 아직 서버에서 아무것도 하지 않는다")
        return ApiResponseUtil.success(message = AuthMessage.LOGOUT_SUCCESS)
    }
}
