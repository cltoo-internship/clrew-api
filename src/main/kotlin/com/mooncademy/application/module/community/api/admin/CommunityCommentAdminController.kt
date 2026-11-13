package com.mooncademy.application.module.community.api.admin

import com.mooncademy.application.module.community.message.CommunityMessage
import com.mooncademy.application.module.community.service.CommunityCommentService
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/admin/communities/{communityId}/posts/{communityPostId}/comments")
class CommunityCommentAdminController(
    private val communityCommentService: CommunityCommentService,
) {
    @DeleteMapping("/{communityCommentId}")
    fun deleteCommunityComment(
        @PathVariable communityId: Long,
        @PathVariable communityPostId: Long,
        @PathVariable communityCommentId: Long,
    ): ResponseEntity<ApiResponse<Nothing>> {
        communityCommentService.deleteCommunityCommentByAdmin(communityId, communityPostId, communityCommentId)
        return ApiResponseUtil.deleteSuccess(message = CommunityMessage.DELETE_COMMUNITY_COMMENT_SUCCESS)
    }
}
