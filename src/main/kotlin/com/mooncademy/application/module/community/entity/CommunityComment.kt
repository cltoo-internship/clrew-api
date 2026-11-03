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
    name = "community_comment",
    indexes = [
        Index(name = "idx_community_comment_community_post_id", columnList = "community_post_id"),
        Index(name = "idx_community_comment_member_id_community_post_id", columnList = "member_id, community_post_id"),
    ],
)
class CommunityComment(
    @Column(name = "community_post_id")
    var communityPostId: Long,
    @Column(name = "member_id")
    var memberId: Long,
    @Column(name = "content", columnDefinition = "text")
    var content: String,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long? = null

    @Column(name = "deleted_at")
    var deletedAt: LocalDateTime? = null
}
