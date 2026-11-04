package com.mooncademy.application.module.challenge.entity

import com.mooncademy.application.module.common.entity.BaseTimeEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.time.LocalDate

@Entity
@Table(
    name = "certification_race",
    uniqueConstraints = [
        UniqueConstraint(
            name = CertificationRace.UQ_CERTIFICATION_RACE_RACE_ID_MEMBER_ID_RUN_DATE,
            columnNames = ["race_id", "member_id", "run_date"],
        ),
    ],
    indexes = [
        Index(name = "idx_certification_race_race_id_id", columnList = "race_id, id"),
        Index(name = "idx_certification_race_race_id_week_number", columnList = "race_id, week_number"),
        Index(name = "idx_certification_race_member_id", columnList = "member_id"),
        Index(name = "idx_certification_race_certification_id", columnList = "certification_id"),
    ],
)
class CertificationRace(
    @Column(name = "certification_id")
    var certificationId: Long,
    @Column(name = "race_id")
    var raceId: Long,
    // certification.member_id 복사본. 같은 대회 하루 1회 유니크 제약에 쓴다
    @Column(name = "member_id")
    var memberId: Long,
    // 인증 시점의 주차. cltoo 동기화로 대회일이 바뀌어도 다시 계산하지 않는다
    @Column(name = "week_number")
    var weekNumber: Int,
    // certification.run_date 복사본. 같은 대회 하루 1회 유니크 제약에 쓴다
    @Column(name = "run_date")
    var runDate: LocalDate,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long? = null

    companion object {
        const val UQ_CERTIFICATION_RACE_RACE_ID_MEMBER_ID_RUN_DATE = "uq_certification_race_race_id_member_id_run_date"
    }
}
