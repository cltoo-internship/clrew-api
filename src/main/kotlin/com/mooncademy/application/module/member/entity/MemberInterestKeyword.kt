package com.mooncademy.application.module.member.entity

import com.mooncademy.application.module.common.entity.BaseTimeEntity
import com.mooncademy.application.module.member.enums.RunningKeyword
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
    name = "member_interest_keyword",
    uniqueConstraints = [
        UniqueConstraint(
            name = MemberInterestKeyword.UQ_MEMBER_INTEREST_KEYWORD_MEMBER_ID_KEYWORD,
            columnNames = ["member_id", "keyword"],
        ),
    ],
)
class MemberInterestKeyword(
    @Column(name = "member_id")
    var memberId: Long,
    @Enumerated(EnumType.STRING)
    @Column(name = "keyword", length = 30)
    var keyword: RunningKeyword,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long? = null

    companion object {
        const val UQ_MEMBER_INTEREST_KEYWORD_MEMBER_ID_KEYWORD = "uq_member_interest_keyword_member_id_keyword"
    }
}
