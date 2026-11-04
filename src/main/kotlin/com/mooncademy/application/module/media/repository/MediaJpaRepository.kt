package com.mooncademy.application.module.media.repository

import com.mooncademy.application.module.media.entity.Media
import org.springframework.data.jpa.repository.JpaRepository

interface MediaJpaRepository : JpaRepository<Media, Long> {
    fun findAllByIdInAndDeletedAtIsNull(ids: List<Long>): List<Media>
}
