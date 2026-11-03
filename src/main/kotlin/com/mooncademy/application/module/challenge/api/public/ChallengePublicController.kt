package com.mooncademy.application.module.challenge.api.public

import com.mooncademy.application.module.auth.dto.AuthenticatedMember
import com.mooncademy.application.module.challenge.dto.ChallengeSummaryResponse
import com.mooncademy.application.module.challenge.message.ChallengeMessage
import com.mooncademy.application.module.challenge.service.ChallengeService
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/public/races/{raceId}/challenge")
class ChallengePublicController(
    private val challengeService: ChallengeService,
) {
    @GetMapping
    fun getRaceChallenge(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember?,
        @PathVariable raceId: Long,
    ): ResponseEntity<ApiResponse<ChallengeSummaryResponse>> =
        ApiResponseUtil.readSuccess(
            data = challengeService.getRaceChallenge(raceId, authenticatedMember?.memberId),
            message = ChallengeMessage.GET_RACE_CHALLENGE_SUCCESS,
        )
}
