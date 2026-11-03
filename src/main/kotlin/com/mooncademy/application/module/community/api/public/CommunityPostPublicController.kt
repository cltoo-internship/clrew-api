package com.mooncademy.application.module.community.api.public

import com.mooncademy.application.module.community.dto.CommunityPostDetailResponse
import com.mooncademy.application.module.community.dto.CommunityPostSummaryResponse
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
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/public/communities/{communityId}/posts")
@Validated
class CommunityPostPublicController(
    private val communityPostService: CommunityPostService,
) {
    @GetMapping
    fun searchCommunityPosts(
        @PathVariable communityId: Long,
        @RequestParam(required = false) communityPostCategoryId: Long?,
        @RequestParam(required = false) @Size(max = 100) keyword: String?,
        @RequestParam(defaultValue = "0") @Min(0) page: Int,
        @RequestParam(defaultValue = "20") @Min(1) @Max(50) size: Int,
    ): ResponseEntity<ApiResponse<Page<CommunityPostSummaryResponse>>> =
        ApiResponseUtil.readSuccess(
            data = communityPostService.searchCommunityPosts(
                communityId,
                communityPostCategoryId,
                keyword,
                PageRequest.of(page, size),
            ),
            message = CommunityMessage.GET_COMMUNITY_POSTS_SUCCESS,
        )

    @GetMapping("/{communityPostId}")
    fun getCommunityPostDetail(
        @PathVariable communityId: Long,
        @PathVariable communityPostId: Long,
    ): ResponseEntity<ApiResponse<CommunityPostDetailResponse>> =
        ApiResponseUtil.readSuccess(
            data = communityPostService.getCommunityPostDetailAndIncreaseViewCount(communityId, communityPostId),
            message = CommunityMessage.GET_COMMUNITY_POST_SUCCESS,
        )
}
