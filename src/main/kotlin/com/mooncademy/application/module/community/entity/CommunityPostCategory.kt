package com.mooncademy.application.module.community.entity

import com.mooncademy.application.module.common.entity.BaseTimeEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(
    name = "community_post_category",
    indexes = [Index(name = "idx_community_post_category_community_id", columnList = "community_id")],
)
class CommunityPostCategory(
    @Column(name = "community_id")
    var communityId: Long,
    @Column(name = "name", length = 50)
    var name: String,
    @Column(name = "after_race_only")
    var afterRaceOnly: Boolean = false,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long? = null

    @Column(name = "deleted_at")
    var deletedAt: LocalDateTime? = null
}
