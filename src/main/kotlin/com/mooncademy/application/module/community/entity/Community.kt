package com.mooncademy.application.module.community.entity

import com.mooncademy.application.module.common.entity.BaseTimeEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.time.LocalDateTime

@Entity
@Table(
    name = "community",
    uniqueConstraints = [UniqueConstraint(name = Community.UQ_COMMUNITY_RACE_ID, columnNames = ["race_id"])],
)
class Community(
    @Column(name = "race_id")
    var raceId: Long,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long? = null

    @Column(name = "deleted_at")
    var deletedAt: LocalDateTime? = null

    companion object {
        const val UQ_COMMUNITY_RACE_ID = "uq_community_race_id"
    }
}
