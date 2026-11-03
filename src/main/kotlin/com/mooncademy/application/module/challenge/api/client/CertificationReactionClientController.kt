package com.mooncademy.application.module.challenge.api.client

import com.mooncademy.application.module.auth.dto.AuthenticatedMember
import com.mooncademy.application.module.challenge.enums.CheerEmoji
import com.mooncademy.application.module.challenge.message.ChallengeMessage
import com.mooncademy.application.module.challenge.service.CertificationReactionService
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
@RequestMapping("/api/v1/client/certifications/{certificationId}/reactions/{emoji}")
class CertificationReactionClientController(
    private val certificationReactionService: CertificationReactionService,
) {
    @PostMapping
    fun createReaction(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
        @PathVariable certificationId: Long,
        @PathVariable emoji: CheerEmoji,
    ): ResponseEntity<ApiResponse<Nothing>> {
        certificationReactionService.createReaction(authenticatedMember.memberId, certificationId, emoji)
        return ApiResponseUtil.success(message = ChallengeMessage.CREATE_REACTION_SUCCESS)
    }

    @DeleteMapping
    fun deleteReaction(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
        @PathVariable certificationId: Long,
        @PathVariable emoji: CheerEmoji,
    ): ResponseEntity<ApiResponse<Nothing>> {
        certificationReactionService.deleteReaction(authenticatedMember.memberId, certificationId, emoji)
        return ApiResponseUtil.deleteSuccess(message = ChallengeMessage.DELETE_REACTION_SUCCESS)
    }
}
