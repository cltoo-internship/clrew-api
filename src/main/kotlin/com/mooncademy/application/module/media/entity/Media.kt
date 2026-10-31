package com.mooncademy.application.module.media.entity

import com.mooncademy.application.module.common.entity.BaseTimeEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "media")
class Media(
    @Column(name = "member_id")
    var memberId: Long,
    @Column(name = "storage_key")
    var storageKey: String,
    @Column(name = "content_type")
    var contentType: String,
    @Column(name = "file_size")
    var fileSize: Long,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long? = null

    @Column(name = "deleted_at")
    var deletedAt: LocalDateTime? = null
}
