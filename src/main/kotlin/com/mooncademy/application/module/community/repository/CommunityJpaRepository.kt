package com.mooncademy.application.module.community.repository

import com.mooncademy.application.module.community.entity.Community
import org.springframework.data.jpa.repository.JpaRepository

interface CommunityJpaRepository : JpaRepository<Community, Long> {
    fun existsByIdAndDeletedAtIsNull(id: Long): Boolean

    fun findAllByRaceIdInAndDeletedAtIsNull(raceIds: List<Long>): List<Community>
}
