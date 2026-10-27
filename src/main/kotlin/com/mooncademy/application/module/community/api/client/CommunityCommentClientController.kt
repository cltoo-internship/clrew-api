package com.mooncademy.application.module.community.api.client

import com.mooncademy.application.module.auth.dto.AuthenticatedMember
import com.mooncademy.application.module.community.dto.CommunityCommentRequest
import com.mooncademy.application.module.community.dto.CreateCommunityCommentResponse
import com.mooncademy.application.module.community.message.CommunityMessage
import com.mooncademy.application.module.community.service.CommunityCommentService
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/client/communities/{communityId}/posts/{communityPostId}/comments")
class CommunityCommentClientController(
    private val communityCommentService: CommunityCommentService,
) {
    @PostMapping
    fun createCommunityComment(
        @PathVariable communityId: Long,
        @PathVariable communityPostId: Long,
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
        @Valid @RequestBody request: CommunityCommentRequest,
    ): ResponseEntity<ApiResponse<CreateCommunityCommentResponse>> =
        ApiResponseUtil.createSuccess(
            data = communityCommentService.createCommunityComment(
                communityId,
                communityPostId,
                authenticatedMember.memberId,
                request,
            ),
            message = CommunityMessage.CREATE_COMMUNITY_COMMENT_SUCCESS,
        )

    @DeleteMapping("/{communityCommentId}")
    fun deleteCommunityComment(
        @PathVariable communityId: Long,
        @PathVariable communityPostId: Long,
        @PathVariable communityCommentId: Long,
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
    ): ResponseEntity<ApiResponse<Nothing>> {
        communityCommentService.deleteCommunityComment(
            communityId,
            communityPostId,
            communityCommentId,
            authenticatedMember.memberId,
        )
        return ApiResponseUtil.deleteSuccess(message = CommunityMessage.DELETE_COMMUNITY_COMMENT_SUCCESS)
    }
}
