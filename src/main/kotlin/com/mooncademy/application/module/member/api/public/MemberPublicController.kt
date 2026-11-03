package com.mooncademy.application.module.member.api.public

import com.mooncademy.application.module.member.dto.MemberNameAvailabilityResponse
import com.mooncademy.application.module.member.dto.MemberProfileResponse
import com.mooncademy.application.module.member.message.MemberMessage
import com.mooncademy.application.module.member.service.MemberService
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/public/members")
@Validated
class MemberPublicController(
    private val memberService: MemberService,
) {
    @GetMapping("/names/availability")
    fun checkNameAvailability(
        @RequestParam @NotBlank(message = "닉네임을 입력해주세요.") @Size(max = 33, message = "닉네임이 너무 깁니다.") name: String,
    ): ResponseEntity<ApiResponse<MemberNameAvailabilityResponse>> =
        ApiResponseUtil.readSuccess(
            data = memberService.checkNameAvailability(name),
            message = MemberMessage.CHECK_NAME_AVAILABILITY_SUCCESS,
        )

    @GetMapping("/{memberId}")
    fun getMemberProfile(@PathVariable memberId: Long): ResponseEntity<ApiResponse<MemberProfileResponse>> =
        ApiResponseUtil.readSuccess(
            data = memberService.getMemberProfile(memberId),
            message = MemberMessage.GET_MEMBER_PROFILE_SUCCESS,
        )
}
