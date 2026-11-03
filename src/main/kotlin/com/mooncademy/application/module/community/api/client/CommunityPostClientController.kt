package com.mooncademy.application.module.community.api.client

import com.mooncademy.application.module.auth.dto.AuthenticatedMember
import com.mooncademy.application.module.community.dto.CommunityPostRequest
import com.mooncademy.application.module.community.dto.CreateCommunityPostResponse
import com.mooncademy.application.module.community.message.CommunityMessage
import com.mooncademy.application.module.community.service.CommunityPostService
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import jakarta.validation.Valid
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/v1/client/communities/{communityId}/posts")
class CommunityPostClientController(
    private val communityPostService: CommunityPostService,
) {
    @PostMapping(consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun createCommunityPost(
        @PathVariable communityId: Long,
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
        @Valid @RequestPart("request") request: CommunityPostRequest,
        @RequestPart("images", required = false) images: List<MultipartFile>?,
    ): ResponseEntity<ApiResponse<CreateCommunityPostResponse>> =
        ApiResponseUtil.createSuccess(
            data = communityPostService.createCommunityPost(
                communityId,
                authenticatedMember.memberId,
                request,
                images.orEmpty(),
            ),
            message = CommunityMessage.CREATE_COMMUNITY_POST_SUCCESS,
        )

    @PutMapping("/{communityPostId}")
    fun updateCommunityPost(
        @PathVariable communityId: Long,
        @PathVariable communityPostId: Long,
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
        @Valid @RequestBody request: CommunityPostRequest,
    ): ResponseEntity<ApiResponse<Nothing>> {
        communityPostService.updateCommunityPost(communityId, communityPostId, authenticatedMember.memberId, request)
        return ApiResponseUtil.updateSuccess(data = null, message = CommunityMessage.UPDATE_COMMUNITY_POST_SUCCESS)
    }

    @DeleteMapping("/{communityPostId}")
    fun deleteCommunityPost(
        @PathVariable communityId: Long,
        @PathVariable communityPostId: Long,
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
    ): ResponseEntity<ApiResponse<Nothing>> {
        communityPostService.deleteCommunityPost(communityId, communityPostId, authenticatedMember.memberId)
        return ApiResponseUtil.deleteSuccess(message = CommunityMessage.DELETE_COMMUNITY_POST_SUCCESS)
    }
}
