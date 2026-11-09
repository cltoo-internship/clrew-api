package com.mooncademy.application.module.community.api.client

import com.mooncademy.application.module.auth.dto.AuthenticatedMember
import com.mooncademy.application.module.community.dto.BookmarkedRaceCommunityPostsResponse
import com.mooncademy.application.module.community.dto.MyCommentedPostResponse
import com.mooncademy.application.module.community.dto.MyCommunityActivityResponse
import com.mooncademy.application.module.community.dto.MyCommunityPostResponse
import com.mooncademy.application.module.community.message.CommunityMessage
import com.mooncademy.application.module.community.service.MyCommunityActivityService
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
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/client/members/me")
@Validated
class MyCommunityActivityClientController(
    private val myCommunityActivityService: MyCommunityActivityService,
) {
    @GetMapping("/community-activity")
    fun getMyCommunityActivity(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
    ): ResponseEntity<ApiResponse<MyCommunityActivityResponse>> =
        ApiResponseUtil.readSuccess(
            data = myCommunityActivityService.getMyCommunityActivity(authenticatedMember.memberId),
            message = CommunityMessage.GET_MY_COMMUNITY_ACTIVITY_SUCCESS,
        )

    @GetMapping("/community-posts")
    fun getMyCommunityPosts(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
        @RequestParam(defaultValue = "0") @Min(0) page: Int,
        @RequestParam(defaultValue = "20") @Min(1) @Max(50) size: Int,
    ): ResponseEntity<ApiResponse<Page<MyCommunityPostResponse>>> =
        ApiResponseUtil.readSuccess(
            data = myCommunityActivityService.getMyCommunityPosts(authenticatedMember.memberId, PageRequest.of(page, size)),
            message = CommunityMessage.GET_MY_COMMUNITY_POSTS_SUCCESS,
        )

    @GetMapping("/community-comments")
    fun getMyCommentedCommunityPosts(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
        @RequestParam(defaultValue = "0") @Min(0) page: Int,
        @RequestParam(defaultValue = "20") @Min(1) @Max(50) size: Int,
    ): ResponseEntity<ApiResponse<Page<MyCommentedPostResponse>>> =
        ApiResponseUtil.readSuccess(
            data = myCommunityActivityService.getMyCommentedCommunityPosts(
                authenticatedMember.memberId,
                PageRequest.of(page, size),
            ),
            message = CommunityMessage.GET_MY_COMMENTED_COMMUNITY_POSTS_SUCCESS,
        )

    @GetMapping("/race-bookmarks/community-posts")
    fun getBookmarkedRaceCommunityPosts(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
    ): ResponseEntity<ApiResponse<List<BookmarkedRaceCommunityPostsResponse>>> =
        ApiResponseUtil.readSuccess(
            data = myCommunityActivityService.getBookmarkedRaceCommunityPosts(authenticatedMember.memberId),
            message = CommunityMessage.GET_BOOKMARKED_RACE_COMMUNITY_POSTS_SUCCESS,
        )
}
