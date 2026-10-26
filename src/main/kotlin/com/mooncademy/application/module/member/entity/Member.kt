package com.mooncademy.application.module.member.entity

import com.mooncademy.application.module.common.entity.BaseTimeEntity
import com.mooncademy.application.module.member.enums.MemberRole
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.time.LocalDateTime

@Entity
@Table(
    name = "member",
    uniqueConstraints = [UniqueConstraint(name = Member.UQ_MEMBER_EMAIL, columnNames = ["email"])],
)
class Member(
    @Column(name = "email")
    var email: String,
    @Column(name = "password")
    var password: String,
    @Column(name = "name")
    var name: String,
    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    var role: MemberRole = MemberRole.USER,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long? = null

    @Column(name = "deleted_at")
    var deletedAt: LocalDateTime? = null

    companion object {
        const val UQ_MEMBER_EMAIL = "uq_member_email"
    }
}
