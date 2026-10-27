package com.mooncademy.application.module.race.entity

import com.mooncademy.application.module.common.entity.BaseTimeEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "race")
class Race(
    @Column(name = "name", length = 200)
    var name: String,
    @Column(name = "location", length = 300)
    var location: String,
    @Column(name = "start_at")
    var startAt: LocalDateTime,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long? = null

    @Column(name = "deleted_at")
    var deletedAt: LocalDateTime? = null
}
