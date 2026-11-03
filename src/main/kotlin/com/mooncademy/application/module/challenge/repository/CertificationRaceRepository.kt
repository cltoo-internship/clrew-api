package com.mooncademy.application.module.challenge.repository

import com.mooncademy.application.module.challenge.dto.MyCertifiedRaceResponse
import com.mooncademy.application.module.challenge.entity.CertificationRace
import com.mooncademy.application.module.challenge.exception.ChallengeException
import com.mooncademy.application.module.challenge.repositoryimpl.CertificationRaceRepositorySupport
import com.mooncademy.application.util.violatedConstraintName
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Component

@Component
class CertificationRaceRepository(
    private val certificationRaceJpaRepository: CertificationRaceJpaRepository,
    private val certificationRaceRepositorySupport: CertificationRaceRepositorySupport,
) {
    fun findMyCertificationRaces(memberId: Long): List<CertificationRace> =
        certificationRaceJpaRepository.findAllByMemberId(memberId)

    fun findMyCertificationRacesInRace(memberId: Long, raceId: Long): List<CertificationRace> =
        certificationRaceJpaRepository.findAllByMemberIdAndRaceId(memberId, raceId)

    fun findMyCertificationRacesInWeek(memberId: Long, raceIds: List<Long>, weekNumber: Int): List<CertificationRace> =
        certificationRaceJpaRepository.findAllByMemberIdAndRaceIdInAndWeekNumber(memberId, raceIds, weekNumber)

    fun findMyCertifiedRaces(memberId: Long): List<MyCertifiedRaceResponse> =
        certificationRaceRepositorySupport.findMyCertifiedRaces(memberId)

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
