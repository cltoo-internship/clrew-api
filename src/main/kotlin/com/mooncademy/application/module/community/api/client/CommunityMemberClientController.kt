package com.mooncademy.application.module.community.api.client

import com.mooncademy.application.module.auth.dto.AuthenticatedMember
import com.mooncademy.application.module.community.message.CommunityMessage
import com.mooncademy.application.module.community.service.CommunityService
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/client/communities/{communityId}/members/me")
class CommunityMemberClientController(
    private val communityService: CommunityService,
) {
    @PostMapping
    fun joinCommunity(
        @PathVariable communityId: Long,
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
    ): ResponseEntity<ApiResponse<Nothing>> {
        communityService.joinCommunity(communityId, authenticatedMember.memberId)
        return ApiResponseUtil.success(message = CommunityMessage.JOIN_COMMUNITY_SUCCESS)
    }

    @DeleteMapping
    fun leaveCommunity(
        @PathVariable communityId: Long,
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
    ): ResponseEntity<ApiResponse<Nothing>> {
        communityService.leaveCommunity(communityId, authenticatedMember.memberId)
        return ApiResponseUtil.deleteSuccess(message = CommunityMessage.LEAVE_COMMUNITY_SUCCESS)
    }
}
