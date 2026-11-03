package com.mooncademy.application.module.challenge.entity

import com.mooncademy.application.module.challenge.dto.CardRecord
import com.mooncademy.application.module.challenge.dto.CardSticker
import com.mooncademy.application.module.challenge.enums.CertificationTemplate
import com.mooncademy.application.module.common.entity.BaseTimeEntity
import io.hypersistence.utils.hibernate.type.json.JsonBinaryType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.Table
import org.hibernate.annotations.Type
import java.time.LocalDate

@Entity
@Table(
    name = "certification",
    indexes = [Index(name = "idx_certification_member_id_id", columnList = "member_id, id")],
)
class Certification(
    @Column(name = "member_id")
    var memberId: Long,
    @Column(name = "run_date")
    var runDate: LocalDate,
    @Column(name = "distance_m")
    var distanceM: Int,
    @Column(name = "duration_sec")
    var durationSec: Int,
    @Column(name = "media_id")
    var mediaId: Long? = null,
    @Enumerated(EnumType.STRING)
    @Column(name = "card_template", length = 20)
    var cardTemplate: CertificationTemplate,
    @Column(name = "card_color_index")
    var cardColorIndex: Int? = null,
    @Type(JsonBinaryType::class)
    @Column(name = "card_record", columnDefinition = "jsonb")
    var cardRecord: CardRecord? = null,
    @Type(JsonBinaryType::class)
    @Column(name = "card_stickers", columnDefinition = "jsonb")
    var cardStickers: List<CardSticker> = emptyList(),
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long? = null
}
