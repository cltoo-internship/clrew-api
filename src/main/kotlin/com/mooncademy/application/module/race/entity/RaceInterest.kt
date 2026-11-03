package com.mooncademy.application.module.race.entity

import com.mooncademy.application.module.common.entity.BaseTimeEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint

/** 관심 이벤트: 회원이 관심 등록한 대회 */
@Entity
@Table(
    name = "race_interest",
    uniqueConstraints = [
        UniqueConstraint(
            name = RaceInterest.UQ_RACE_INTEREST_MEMBER_ID_RACE_ID,
            columnNames = ["member_id", "race_id"],
        ),
    ],
    indexes = [Index(name = "idx_race_interest_race_id", columnList = "race_id")],
)
class RaceInterest(
    @Column(name = "member_id")
    var memberId: Long,
    @Column(name = "race_id")
    var raceId: Long,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long? = null

    companion object {
        const val UQ_RACE_INTEREST_MEMBER_ID_RACE_ID = "uq_race_interest_member_id_race_id"
    }
}
