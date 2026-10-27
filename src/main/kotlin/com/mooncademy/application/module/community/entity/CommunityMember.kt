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
    name = "community_member",
    uniqueConstraints = [
        UniqueConstraint(
            name = "uq_community_member_community_id_member_id",
            columnNames = ["community_id", "member_id"],
        ),
    ],
)
class CommunityMember(
    @Column(name = "community_id")
    var communityId: Long,
    @Column(name = "member_id")
    var memberId: Long,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long? = null
}
