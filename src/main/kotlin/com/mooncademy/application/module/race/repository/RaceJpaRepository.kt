package com.mooncademy.application.module.race.repository

import com.mooncademy.application.module.race.entity.Race
import com.mooncademy.application.module.race.enums.RaceSource
import org.springframework.data.jpa.repository.JpaRepository

interface RaceJpaRepository : JpaRepository<Race, Long> {
    fun findBySourceAndSourceId(source: RaceSource, sourceId: Long): Race?

    fun findByIdAndDeletedAtIsNull(id: Long): Race?
}
