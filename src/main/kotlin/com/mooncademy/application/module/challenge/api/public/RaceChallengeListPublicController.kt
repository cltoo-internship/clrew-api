package com.mooncademy.application.module.challenge.api.public

import com.mooncademy.application.module.auth.dto.AuthenticatedMember
import com.mooncademy.application.module.challenge.dto.RaceChallengeListItemResponse
import com.mooncademy.application.module.challenge.message.ChallengeMessage
import com.mooncademy.application.module.challenge.service.ChallengeService
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/public/races/challenges")
class RaceChallengeListPublicController(
    private val challengeService: ChallengeService,
) {
    @GetMapping
    fun getRaceChallenges(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember?,
    ): ResponseEntity<ApiResponse<List<RaceChallengeListItemResponse>>> =
        ApiResponseUtil.readSuccess(
            data = challengeService.getRaceChallenges(authenticatedMember?.memberId),
            message = ChallengeMessage.GET_RACE_CHALLENGES_SUCCESS,
        )
}
