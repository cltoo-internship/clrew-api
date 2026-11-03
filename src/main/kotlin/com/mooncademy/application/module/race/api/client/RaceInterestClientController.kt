package com.mooncademy.application.module.race.api.client

import com.mooncademy.application.module.auth.dto.AuthenticatedMember
import com.mooncademy.application.module.race.dto.MyRaceInterestResponse
import com.mooncademy.application.module.race.message.RaceMessage
import com.mooncademy.application.module.race.service.RaceInterestService
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/client/members/me/race-interests")
class RaceInterestClientController(
    private val raceInterestService: RaceInterestService,
) {
    @GetMapping
    fun getMyRaceInterests(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
    ): ResponseEntity<ApiResponse<List<MyRaceInterestResponse>>> =
        ApiResponseUtil.readSuccess(
            data = raceInterestService.getMyRaceInterests(authenticatedMember.memberId),
            message = RaceMessage.GET_MY_RACE_INTERESTS_SUCCESS,
        )
}
