package com.mooncademy.application.module.challenge.repository

import com.mooncademy.application.module.challenge.dto.MyCertifiedRaceSummary
import com.mooncademy.application.module.challenge.dto.RaceMemberCertificationCount
import com.mooncademy.application.module.challenge.entity.CertificationRace
import com.mooncademy.application.module.challenge.exception.ChallengeException
import com.mooncademy.application.module.challenge.repositoryimpl.CertificationRaceRepositorySupport
import com.mooncademy.application.util.violatedConstraintName
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Component
import java.time.LocalDate

@Component
class CertificationRaceRepository(
    private val certificationRaceJpaRepository: CertificationRaceJpaRepository,
    private val certificationRaceRepositorySupport: CertificationRaceRepositorySupport,
) {
    /** 인증은 하루 1번이라 그날 내 인증은 많아야 1건이다. */
    fun findMyCertificationIdOn(memberId: Long, runDate: LocalDate): Long? =
        certificationRaceJpaRepository.findFirstByMemberIdAndRunDate(memberId, runDate)?.certificationId

    fun findMyCertificationRaces(memberId: Long): List<CertificationRace> =
        certificationRaceJpaRepository.findAllByMemberId(memberId)

    fun findMyCertificationRacesInRace(memberId: Long, raceId: Long): List<CertificationRace> =
        certificationRaceJpaRepository.findAllByMemberIdAndRaceId(memberId, raceId)

    fun findMyCertificationRacesInRaces(memberId: Long, raceIds: List<Long>): List<CertificationRace> =
        certificationRaceJpaRepository.findAllByMemberIdAndRaceIdIn(memberId, raceIds)

    fun findMyCertificationRacesInWeek(memberId: Long, raceIds: List<Long>, weekNumber: Int): List<CertificationRace> =
        certificationRaceJpaRepository.findAllByMemberIdAndRaceIdInAndWeekNumber(memberId, raceIds, weekNumber)

    fun findMyCertifiedRaces(memberId: Long): List<MyCertifiedRaceSummary> =
        certificationRaceRepositorySupport.findMyCertifiedRaces(memberId)

    fun findMemberCertificationCountsInWeek(raceId: Long, weekNumber: Int): List<Long> =
        certificationRaceRepositorySupport.findMemberCertificationCountsInWeek(raceId, weekNumber)

    fun findMemberCertificationCountsInWeeks(weekNumberByRaceId: Map<Long, Int>): List<RaceMemberCertificationCount> =
        certificationRaceRepositorySupport.findMemberCertificationCountsInWeeks(weekNumberByRaceId)

    fun countCertifiedMembers(raceId: Long): Long =
        certificationRaceRepositorySupport.countCertifiedMembers(raceId)

    // id 내림차순이라 대회별로 묶으면 최근에 인증한 회원이 앞에 온다
    fun findCertificationRacesOn(raceIds: List<Long>, runDate: LocalDate): List<CertificationRace> =
        certificationRaceJpaRepository.findAllByRaceIdInAndRunDateOrderByIdDesc(raceIds, runDate)

    fun findRaceCertificationIds(raceId: Long, pageable: Pageable): Page<Long> =
        certificationRaceRepositorySupport.findRaceCertificationIds(raceId, pageable)

    fun findLatestCertificationIds(raceIds: List<Long>, excludedMemberId: Long?, limit: Long): List<Long> =
        certificationRaceRepositorySupport.findLatestCertificationIds(raceIds, excludedMemberId, limit)

    fun findCertificationRaces(certificationIds: List<Long>): List<CertificationRace> =
        certificationRaceJpaRepository.findAllByCertificationIdIn(certificationIds)

    /**
     * 동시 요청 예: 1번 트랜잭션이 (race_id, member_id, run_date) 를 insert 하고 커밋 →
     * certificationValidator.validateRemainingCertification 을 이미 통과한 2번 트랜잭션이 같은 키를 insert 하다
     * 유니크 위반 → 409 로 바꾼다.
     */
    fun saveCertificationRaces(certificationRaces: List<CertificationRace>): List<CertificationRace> =
        try {
            certificationRaceJpaRepository.saveAllAndFlush(certificationRaces)
        } catch (e: DataIntegrityViolationException) {
            throw when (e.violatedConstraintName()) {
                CertificationRace.UQ_CERTIFICATION_RACE_RACE_ID_MEMBER_ID_RUN_DATE ->
                    ChallengeException.CertificationRaceDuplicatedException(cause = e)
                else -> e
            }
        }
}
