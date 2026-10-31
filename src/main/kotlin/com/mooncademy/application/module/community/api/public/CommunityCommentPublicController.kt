package com.mooncademy.application.module.community.api.public

import com.mooncademy.application.module.community.dto.CommunityCommentResponse
import com.mooncademy.application.module.community.message.CommunityMessage
import com.mooncademy.application.module.community.service.CommunityCommentService
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/public/communities/{communityId}/posts/{communityPostId}/comments")
class CommunityCommentPublicController(
    private val communityCommentService: CommunityCommentService,
) {
    @GetMapping
    fun getCommunityComments(
        @PathVariable communityId: Long,
        @PathVariable communityPostId: Long,
    ): ResponseEntity<ApiResponse<List<CommunityCommentResponse>>> =
        ApiResponseUtil.readSuccess(
            data = communityCommentService.getCommunityComments(communityId, communityPostId),
            message = CommunityMessage.GET_COMMUNITY_COMMENTS_SUCCESS,
        )
}
