package com.mooncademy.application.module.community.entity

import com.mooncademy.application.module.common.entity.BaseTimeEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint

@Entity
@Table(
    name = "community_post_image",
    uniqueConstraints = [
        UniqueConstraint(
            name = "uq_community_post_image_community_post_id_sort_order",
            columnNames = ["community_post_id", "sort_order"],
        ),
    ],
)
class CommunityPostImage(
    @Column(name = "community_post_id")
    var communityPostId: Long,
    @Column(name = "media_id")
    var mediaId: Long,
    @Column(name = "sort_order")
    var sortOrder: Int,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long? = null
}
