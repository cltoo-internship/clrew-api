package com.mooncademy.application.module.challenge.api.public

import com.mooncademy.application.module.auth.dto.AuthenticatedMember
import com.mooncademy.application.module.challenge.dto.HomeCertificationFeedResponse
import com.mooncademy.application.module.challenge.message.ChallengeMessage
import com.mooncademy.application.module.challenge.service.ChallengeService
import com.mooncademy.application.module.member.enums.RunningKeyword
import com.mooncademy.application.module.member.enums.RunningPace
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/public/certifications")
class CertificationPublicController(
    private val challengeService: ChallengeService,
) {
    @GetMapping("/home-feed")
    fun getHomeCertificationFeed(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember?,
        @RequestParam(required = false) interestKeywords: Set<RunningKeyword>?,
        // 페이스별 대회 매칭 기준이 아직 없어 받기만 하고 거르는 데는 쓰지 않는다
        @RequestParam(required = false) runningPace: RunningPace?,
    ): ResponseEntity<ApiResponse<HomeCertificationFeedResponse>> =
        ApiResponseUtil.readSuccess(
            data = challengeService.getHomeCertificationFeed(authenticatedMember?.memberId, interestKeywords.orEmpty()),
            message = ChallengeMessage.GET_HOME_CERTIFICATION_FEED_SUCCESS,
        )
}
