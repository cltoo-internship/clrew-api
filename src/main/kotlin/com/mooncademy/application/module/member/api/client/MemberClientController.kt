package com.mooncademy.application.module.member.api.client

import com.mooncademy.application.module.auth.dto.AuthenticatedMember
import com.mooncademy.application.module.member.dto.MyProfileResponse
import com.mooncademy.application.module.member.dto.OnboardingRequest
import com.mooncademy.application.module.member.message.MemberMessage
import com.mooncademy.application.module.member.service.MemberService
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/client/members")
@Validated
class MemberClientController(
    private val memberService: MemberService,
) {
    @GetMapping("/me")
    fun getMyProfile(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
    ): ResponseEntity<ApiResponse<MyProfileResponse>> =
        ApiResponseUtil.readSuccess(
            data = memberService.getMyProfile(authenticatedMember.memberId),
            message = MemberMessage.GET_MY_PROFILE_SUCCESS,
        )

    @PutMapping("/me/onboarding")
    fun saveOnboarding(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
        @Valid @RequestBody request: OnboardingRequest,
    ): ResponseEntity<ApiResponse<Nothing>> {
        memberService.saveOnboarding(authenticatedMember.memberId, request)
        return ApiResponseUtil.updateSuccess(data = null, message = MemberMessage.SAVE_ONBOARDING_SUCCESS)
    }
}
