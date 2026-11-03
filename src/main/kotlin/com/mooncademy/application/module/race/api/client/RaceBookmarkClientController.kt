package com.mooncademy.application.module.race.api.client

import com.mooncademy.application.module.auth.dto.AuthenticatedMember
import com.mooncademy.application.module.race.dto.MyBookmarkedRaceResponse
import com.mooncademy.application.module.race.message.RaceMessage
import com.mooncademy.application.module.race.service.RaceBookmarkService
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/client/members/me/race-bookmarks")
class RaceBookmarkClientController(
    private val raceBookmarkService: RaceBookmarkService,
) {
    @GetMapping
    fun getMyBookmarkedRaces(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
    ): ResponseEntity<ApiResponse<List<MyBookmarkedRaceResponse>>> =
        ApiResponseUtil.readSuccess(
            data = raceBookmarkService.getBookmarkedRacesOfMember(authenticatedMember.memberId),
            message = RaceMessage.GET_MY_BOOKMARKED_RACES_SUCCESS,
        )

    @PostMapping("/{raceId}")
    fun bookmarkRace(
        @PathVariable raceId: Long,
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
    ): ResponseEntity<ApiResponse<Nothing>> {
        raceBookmarkService.bookmarkRaceForMember(authenticatedMember.memberId, raceId)
        return ApiResponseUtil.success(message = RaceMessage.BOOKMARK_RACE_SUCCESS)
    }

    @DeleteMapping("/{raceId}")
    fun unbookmarkRace(
        @PathVariable raceId: Long,
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
    ): ResponseEntity<ApiResponse<Nothing>> {
        raceBookmarkService.unbookmarkRaceForMember(authenticatedMember.memberId, raceId)
        return ApiResponseUtil.success(message = RaceMessage.UNBOOKMARK_RACE_SUCCESS)
    }
}
