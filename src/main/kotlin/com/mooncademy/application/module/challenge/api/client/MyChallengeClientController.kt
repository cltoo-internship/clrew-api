package com.mooncademy.application.module.challenge.api.client

import com.mooncademy.application.module.auth.dto.AuthenticatedMember
import com.mooncademy.application.module.challenge.dto.CertifiableWeekResponse
import com.mooncademy.application.module.challenge.message.ChallengeMessage
import com.mooncademy.application.module.challenge.service.CertificationService
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/client/members/me")
@Validated
class MyChallengeClientController(
    private val certificationService: CertificationService,
) {
    @GetMapping("/certifiable-races")
    fun getCertifiableRaces(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
        @RequestParam(required = false) includeRaceId: Long?,
    ): ResponseEntity<ApiResponse<List<CertifiableWeekResponse>>> =
        ApiResponseUtil.readSuccess(
            data = certificationService.getCertifiableRaces(authenticatedMember.memberId, includeRaceId),
            message = ChallengeMessage.GET_CERTIFIABLE_RACES_SUCCESS,
        )
}
