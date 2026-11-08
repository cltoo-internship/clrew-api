package com.mooncademy.application.module.challenge.api.client

import com.mooncademy.application.module.auth.dto.AuthenticatedMember
import com.mooncademy.application.module.challenge.dto.BookmarkedRaceChallengeResponse
import com.mooncademy.application.module.challenge.dto.CertifiableWeekResponse
import com.mooncademy.application.module.challenge.dto.MyCertificationResponse
import com.mooncademy.application.module.challenge.dto.MyCertifiedRacesResponse
import com.mooncademy.application.module.challenge.dto.MyChallengeRaceResponse
import com.mooncademy.application.module.challenge.dto.MyRaceCertificationsResponse
import com.mooncademy.application.module.challenge.message.ChallengeMessage
import com.mooncademy.application.module.challenge.service.CertificationService
import com.mooncademy.application.module.challenge.service.MyChallengeService
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/client/members/me")
@Validated
class MyChallengeClientController(
    private val certificationService: CertificationService,
    private val myChallengeService: MyChallengeService,
) {
    @GetMapping("/certified-races")
    fun getMyCertifiedRaces(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
    ): ResponseEntity<ApiResponse<MyCertifiedRacesResponse>> =
        ApiResponseUtil.readSuccess(
            data = myChallengeService.getMyCertifiedRaces(authenticatedMember.memberId),
            message = ChallengeMessage.GET_MY_CERTIFIED_RACES_SUCCESS,
        )

    @GetMapping("/certifiable-races")
    fun getCertifiableRaces(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
        @RequestParam(required = false) includeRaceId: Long?,
    ): ResponseEntity<ApiResponse<List<CertifiableWeekResponse>>> =
        ApiResponseUtil.readSuccess(
            data = certificationService.getCertifiableRaces(authenticatedMember.memberId, includeRaceId),
            message = ChallengeMessage.GET_CERTIFIABLE_RACES_SUCCESS,
        )

    @GetMapping("/certified-races/{raceId}/certifications")
    fun getMyRaceCertifications(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
        @PathVariable raceId: Long,
    ): ResponseEntity<ApiResponse<MyRaceCertificationsResponse>> =
        ApiResponseUtil.readSuccess(
            data = myChallengeService.getMyRaceCertifications(authenticatedMember.memberId, raceId),
            message = ChallengeMessage.GET_MY_RACE_CERTIFICATIONS_SUCCESS,
        )

    @GetMapping("/certifications/{certificationId}")
    fun getMyCertification(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
        @PathVariable certificationId: Long,
    ): ResponseEntity<ApiResponse<MyCertificationResponse>> =
        ApiResponseUtil.readSuccess(
            data = myChallengeService.getMyCertification(authenticatedMember.memberId, certificationId),
            message = ChallengeMessage.GET_MY_CERTIFICATION_SUCCESS,
        )

    @GetMapping("/challenge-races")
    fun getMyChallengeRaces(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
    ): ResponseEntity<ApiResponse<List<MyChallengeRaceResponse>>> =
        ApiResponseUtil.readSuccess(
            data = myChallengeService.getMyChallengeRaces(authenticatedMember.memberId),
            message = ChallengeMessage.GET_MY_CHALLENGE_RACES_SUCCESS,
        )

    @GetMapping("/race-bookmarks/challenges")
    fun getBookmarkedRaceChallenges(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
    ): ResponseEntity<ApiResponse<List<BookmarkedRaceChallengeResponse>>> =
        ApiResponseUtil.readSuccess(
            data = myChallengeService.getBookmarkedRaceChallenges(authenticatedMember.memberId),
            message = ChallengeMessage.GET_BOOKMARKED_RACE_CHALLENGES_SUCCESS,
        )
}
