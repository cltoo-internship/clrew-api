package com.mooncademy.application.module.race.entity

import com.mooncademy.application.module.common.entity.BaseTimeEntity
import com.mooncademy.application.module.race.dto.RaceUpdateRequest
import com.mooncademy.application.module.race.enums.RaceProductType
import com.mooncademy.application.module.race.enums.RaceSource
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import org.hibernate.annotations.ColumnDefault
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(
    name = "race",
    uniqueConstraints = [UniqueConstraint(name = Race.UQ_RACE_SOURCE_SOURCE_ID, columnNames = ["source", "source_id"])],
    indexes = [Index(name = "idx_race_start_at", columnList = "start_at")],
)
class Race(
    @Column(name = "name", length = 200)
    var name: String,
    @Column(name = "location", length = 300)
    var location: String,
    @Column(name = "start_at")
    var startAt: LocalDateTime,
    @Column(name = "image_url", length = 1000)
    var imageUrl: String? = null,
    @Column(name = "registration_start_date")
    var registrationStartDate: LocalDate? = null,
    @Column(name = "registration_end_date")
    var registrationEndDate: LocalDate? = null,
    @Column(name = "registration_url", length = 1000)
    var registrationUrl: String? = null,
    @Enumerated(EnumType.STRING)
    @Column(name = "source", length = 30)
    var source: RaceSource? = null,
    @Column(name = "source_id")
    var sourceId: Long? = null,
    @Column(name = "short_name", length = 100)
    var shortName: String? = null,
    // 이 컬럼이 생기기 전에 저장된 대회는 null 이다 (다시 가져오면 채워진다)
    @Enumerated(EnumType.STRING)
    @Column(name = "product_type", length = 40)
    var productType: RaceProductType? = null,
    // 코스 거리 목록을 COURSE_DELIMITER 로 이은 값. 없으면 null
    @Column(name = "courses", length = 500)
    var courses: String? = null,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long? = null

    @Column(name = "deleted_at")
    var deletedAt: LocalDateTime? = null

    @Column(name = "admin_edited_at")
    var adminEditedAt: LocalDateTime? = null

    fun overwriteWith(race: Race) {
        name = race.name
        location = race.location
        startAt = race.startAt
        imageUrl = race.imageUrl
        registrationStartDate = race.registrationStartDate
        registrationEndDate = race.registrationEndDate
        registrationUrl = race.registrationUrl
        productType = race.productType
        courses = race.courses
    }

    fun updateByAdmin(request: RaceUpdateRequest, now: LocalDateTime) {
        name = request.name.trim()
        location = request.location.trim()
        startAt = request.startAt
        imageUrl = request.imageUrl?.trim()?.takeIf { it.isNotEmpty() }
        registrationStartDate = request.registrationStartDate
        registrationEndDate = request.registrationEndDate
        registrationUrl = request.registrationUrl?.trim()?.takeIf { it.isNotEmpty() }
        adminEditedAt = now
    }

    companion object {
        const val UQ_RACE_SOURCE_SOURCE_ID = "uq_race_source_source_id"

        private const val COURSE_DELIMITER = "|"

        fun joinCourses(courses: List<String>): String? =
            courses.distinct().takeIf { it.isNotEmpty() }?.joinToString(COURSE_DELIMITER)

        fun splitCourses(courses: String?): List<String> =
            courses?.split(COURSE_DELIMITER)?.filter { it.isNotBlank() }.orEmpty()
    }
}
