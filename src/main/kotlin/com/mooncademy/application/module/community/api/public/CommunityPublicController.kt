package com.mooncademy.application.module.community.api.public

import com.mooncademy.application.module.community.dto.CommunityPostCategoryResponse
import com.mooncademy.application.module.community.dto.CommunityResponse
import com.mooncademy.application.module.community.message.CommunityMessage
import com.mooncademy.application.module.community.service.CommunityService
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import jakarta.validation.constraints.Positive
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/public/communities")
@Validated
class CommunityPublicController(
    private val communityService: CommunityService,
) {
    @GetMapping
    fun getCommunityByRaceId(
        @RequestParam @Positive raceId: Long,
    ): ResponseEntity<ApiResponse<CommunityResponse>> =
        ApiResponseUtil.readSuccess(
            data = communityService.getCommunityByRaceId(raceId),
            message = CommunityMessage.GET_COMMUNITY_SUCCESS,
        )

    @GetMapping("/{communityId}/post-categories")
    fun getCommunityPostCategories(
        @PathVariable communityId: Long,
    ): ResponseEntity<ApiResponse<List<CommunityPostCategoryResponse>>> =
        ApiResponseUtil.readSuccess(
            data = communityService.getCommunityPostCategories(communityId),
            message = CommunityMessage.GET_COMMUNITY_POST_CATEGORIES_SUCCESS,
        )
}
