package com.mooncademy.application.module.challenge.api.client

import com.mooncademy.application.module.auth.dto.AuthenticatedMember
import com.mooncademy.application.module.challenge.dto.CertificationCardDesign
import com.mooncademy.application.module.challenge.dto.CreateCertificationResponse
import com.mooncademy.application.module.challenge.message.ChallengeMessage
import com.mooncademy.application.module.challenge.service.CertificationService
import com.mooncademy.application.module.media.validator.ValidMediaFile
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import jakarta.validation.Valid
import jakarta.validation.constraints.Digits
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.Positive
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/v1/client/certifications")
@Validated
class CertificationClientController(
    private val certificationService: CertificationService,
) {
    @PostMapping(consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun createCertification(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember,
        @RequestParam
        @NotEmpty(message = "인증할 챌린지를 골라 주세요.")
        raceIds: List<Long>,
        @RequestParam
        @Positive(message = "달린 거리를 확인해 주세요.")
        @Max(1000, message = "달린 거리를 확인해 주세요.")
        @Digits(integer = 4, fraction = 2, message = "거리는 소수점 둘째 자리까지 입력해 주세요.")
        distanceKm: Double,
        @RequestParam
        @Positive(message = "달린 시간을 확인해 주세요.")
        @Max(360000, message = "달린 시간을 확인해 주세요.")
        durationSeconds: Int,
        @Valid @RequestPart card: CertificationCardDesign,
        @ValidMediaFile @RequestPart(required = false) image: MultipartFile?,
    ): ResponseEntity<ApiResponse<CreateCertificationResponse>> =
        ApiResponseUtil.createSuccess(
            data = certificationService.createCertification(
                memberId = authenticatedMember.memberId,
                raceIds = raceIds,
                distanceKm = distanceKm,
                durationSeconds = durationSeconds,
                card = card,
                image = image,
            ),
            message = ChallengeMessage.CREATE_CERTIFICATION_SUCCESS,
        )
}
