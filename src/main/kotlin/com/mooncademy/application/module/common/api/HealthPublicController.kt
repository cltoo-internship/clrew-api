package com.mooncademy.application.module.common.api

import com.mooncademy.application.config.response.common.message.HealthMessage.GET_HEALTH_SUCCESS
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * 헬스체크. 컨트롤러 작성 예시이기도 하다:
 *  - URL 은 /api/v1/{public|client|admin}/{도메인 복수형}
 *  - 응답은 항상 ApiResponseUtil 로 봉투에 담아 ResponseEntity<ApiResponse<T>> 로 내려준다
 *  - @Validated 를 붙여 @RequestParam/@PathVariable 의 jakarta validation 이 동작하게 한다
 */
@RestController
@RequestMapping("/api/v1/public/healths")
@Validated
class HealthPublicController {
    @GetMapping("")
    fun healthCheck(): ResponseEntity<ApiResponse<String>> = ApiResponseUtil.success(GET_HEALTH_SUCCESS, null)
}
