package com.mooncademy.application.module.community.api.public

import com.mooncademy.application.module.auth.dto.AuthenticatedMember
import com.mooncademy.application.module.community.dto.CommunityPostFeedResponse
import com.mooncademy.application.module.community.enums.CommunityPostFeedScope
import com.mooncademy.application.module.community.message.CommunityMessage
import com.mooncademy.application.module.community.service.CommunityPostService
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Size
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/public/community-posts")
@Validated
class CommunityPostFeedPublicController(
    private val communityPostService: CommunityPostService,
) {
    @GetMapping
    fun getCommunityPostFeeds(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember?,
        @RequestParam(defaultValue = "ALL") scope: CommunityPostFeedScope,
        @RequestParam(required = false) raceId: Long?,
        @RequestParam(required = false) @Size(max = 50) categoryName: String?,
        @RequestParam(defaultValue = "0") @Min(0) page: Int,
        @RequestParam(defaultValue = "20") @Min(1) @Max(50) size: Int,
    ): ResponseEntity<ApiResponse<Page<CommunityPostFeedResponse>>> =
        ApiResponseUtil.readSuccess(
            data = communityPostService.getCommunityPostFeeds(
                scope,
                raceId,
                categoryName,
                authenticatedMember?.memberId,
                PageRequest.of(page, size),
            ),
            message = CommunityMessage.GET_COMMUNITY_POST_FEEDS_SUCCESS,
        )
}
