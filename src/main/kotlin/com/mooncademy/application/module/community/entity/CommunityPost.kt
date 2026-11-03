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
    name = "community_post",
    indexes = [
        Index(name = "idx_community_post_community_id_id", columnList = "community_id, id"),
        Index(name = "idx_community_post_member_id_id", columnList = "member_id, id"),
    ],
)
class CommunityPost(
    @Column(name = "community_id")
    var communityId: Long,
    @Column(name = "member_id")
    var memberId: Long,
    @Column(name = "community_post_category_id")
    var communityPostCategoryId: Long? = null,
    @Column(name = "title", length = 200)
    var title: String,
    @Column(name = "content", columnDefinition = "text")
    var content: String,
    @Column(name = "view_count")
    var viewCount: Long = 0,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long? = null

    @Column(name = "deleted_at")
    var deletedAt: LocalDateTime? = null
}
