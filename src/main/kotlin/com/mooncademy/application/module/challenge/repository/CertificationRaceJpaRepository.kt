package com.mooncademy.application.module.challenge.repository

import com.mooncademy.application.module.challenge.entity.CertificationRace
import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDate

interface CertificationRaceJpaRepository : JpaRepository<CertificationRace, Long> {
    fun countByRaceIdAndRunDate(raceId: Long, runDate: LocalDate): Long

    fun findAllByCertificationIdIn(certificationIds: List<Long>): List<CertificationRace>

    fun findAllByMemberId(memberId: Long): List<CertificationRace>

    fun findAllByMemberIdAndRaceId(memberId: Long, raceId: Long): List<CertificationRace>

    fun findAllByMemberIdAndRaceIdInAndWeekNumber(
        memberId: Long,
        raceIds: List<Long>,
        weekNumber: Int,
    ): List<CertificationRace>
}
