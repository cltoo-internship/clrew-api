package com.mooncademy.application.module.community.api.admin

import com.mooncademy.application.module.community.message.CommunityMessage
import com.mooncademy.application.module.community.service.CommunityPostService
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/admin/communities/{communityId}/posts")
class CommunityPostAdminController(
    private val communityPostService: CommunityPostService,
) {
    @DeleteMapping("/{communityPostId}")
    fun deleteCommunityPost(
        @PathVariable communityId: Long,
        @PathVariable communityPostId: Long,
    ): ResponseEntity<ApiResponse<Nothing>> {
        communityPostService.deleteCommunityPostByAdmin(communityId, communityPostId)
        return ApiResponseUtil.deleteSuccess(message = CommunityMessage.DELETE_COMMUNITY_POST_SUCCESS)
    }
}
