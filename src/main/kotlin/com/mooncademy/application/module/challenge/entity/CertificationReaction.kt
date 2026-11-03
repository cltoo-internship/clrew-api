package com.mooncademy.application.module.challenge.entity

import com.mooncademy.application.module.challenge.enums.CheerEmoji
import com.mooncademy.application.module.common.entity.BaseTimeEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint

@Entity
@Table(
    name = "certification_reaction",
    uniqueConstraints = [
        UniqueConstraint(
            name = "uq_certification_reaction_certification_id_member_id_emoji",
            columnNames = ["certification_id", "member_id", "emoji"],
        ),
    ],
)
class CertificationReaction(
    @Column(name = "certification_id")
    var certificationId: Long,
    @Column(name = "member_id")
    var memberId: Long,
    @Enumerated(EnumType.STRING)
    @Column(name = "emoji", length = 20)
    var emoji: CheerEmoji,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long? = null
}
