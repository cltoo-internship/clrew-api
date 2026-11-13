package com.mooncademy.application.module.challenge.dto

import com.mooncademy.application.module.challenge.entity.Certification
import com.mooncademy.application.module.challenge.enums.CertificationTemplate
import com.querydsl.core.annotations.QueryProjection
import jakarta.validation.Valid
import jakarta.validation.constraints.Size

// 사진 + 기록(선택), 스티커 또는 템플릿 + 색상 중 하나. 조합 검사는 certificationValidator.validateCard 가 한다
data class CertificationCardDesign @QueryProjection constructor(
    val template: CertificationTemplate,
    val colorIndex: Int?,

    @field:Valid
    val record: CardRecord?,

    @field:Valid
    @field:Size(max = 3, message = "스티커는 3개까지 넣을 수 있어요.")
    val stickers: List<CardSticker>,
) {
    companion object {
        fun of(certification: Certification): CertificationCardDesign =
            CertificationCardDesign(
                template = certification.cardTemplate,
                colorIndex = certification.cardColorIndex,
                record = certification.cardRecord,
                stickers = certification.cardStickers,
            )
    }
}
