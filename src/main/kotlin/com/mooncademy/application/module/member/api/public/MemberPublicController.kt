package com.mooncademy.application.module.member.api.public

import com.mooncademy.application.module.member.dto.MemberProfileResponse
import com.mooncademy.application.module.member.message.MemberMessage
import com.mooncademy.application.module.member.service.MemberService
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/public/members")
@Validated
class MemberPublicController(
    private val memberService: MemberService,
) {
    @GetMapping("/{memberId}")
    fun getMemberProfile(@PathVariable memberId: Long): ResponseEntity<ApiResponse<MemberProfileResponse>> =
        ApiResponseUtil.readSuccess(
            data = memberService.getMemberProfile(memberId),
            message = MemberMessage.GET_MEMBER_PROFILE_SUCCESS,
        )
}
