package com.mooncademy.application.module.challenge.api.public

import com.mooncademy.application.module.auth.dto.AuthenticatedMember
import com.mooncademy.application.module.challenge.dto.CertificationFeedResponse
import com.mooncademy.application.module.challenge.dto.ChallengeSummaryResponse
import com.mooncademy.application.module.challenge.message.ChallengeMessage
import com.mooncademy.application.module.challenge.service.ChallengeService
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/public/races/{raceId}")
@Validated
class ChallengePublicController(
    private val challengeService: ChallengeService,
) {
    @GetMapping("/challenge")
    fun getRaceChallenge(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember?,
        @PathVariable raceId: Long,
    ): ResponseEntity<ApiResponse<ChallengeSummaryResponse>> =
        ApiResponseUtil.readSuccess(
            data = challengeService.getRaceChallenge(raceId, authenticatedMember?.memberId),
            message = ChallengeMessage.GET_RACE_CHALLENGE_SUCCESS,
        )

    @GetMapping("/certifications")
    fun getRaceCertifications(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember?,
        @PathVariable raceId: Long,
        @RequestParam(defaultValue = "0") @Min(0) page: Int,
        @RequestParam(defaultValue = "20") @Min(1) @Max(50) size: Int,
    ): ResponseEntity<ApiResponse<Page<CertificationFeedResponse>>> =
        ApiResponseUtil.readSuccess(
            data = challengeService.getRaceCertifications(
                raceId,
                authenticatedMember?.memberId,
                PageRequest.of(page, size),
            ),
            message = ChallengeMessage.GET_RACE_CERTIFICATIONS_SUCCESS,
        )
}
