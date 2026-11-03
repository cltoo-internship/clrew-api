package com.mooncademy.application.module.challenge.repository

import com.mooncademy.application.module.challenge.entity.CertificationRace
import org.springframework.data.jpa.repository.JpaRepository

interface CertificationRaceJpaRepository : JpaRepository<CertificationRace, Long> {
    fun findAllByMemberIdAndRaceIdInAndWeekNumber(
        memberId: Long,
        raceIds: List<Long>,
        weekNumber: Int,
    ): List<CertificationRace>
}
