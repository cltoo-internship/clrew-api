package com.mooncademy.application.module.challenge.repositoryimpl

import com.mooncademy.application.config.response.success.CustomPageImpl
import com.mooncademy.application.module.challenge.dto.MyCertifiedRaceResponse
import com.mooncademy.application.module.challenge.dto.QMyCertifiedRaceResponse
import com.mooncademy.application.module.challenge.dto.QRaceMemberCertificationCount
import com.mooncademy.application.module.challenge.dto.RaceMemberCertificationCount
import com.mooncademy.application.module.challenge.entity.QCertificationRace.certificationRace
import com.mooncademy.application.module.race.entity.QRace.race
import com.querydsl.jpa.impl.JPAQueryFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Component

@Component
class CertificationRaceRepositorySupport(
    private val queryFactory: JPAQueryFactory,
) {
    // soft delete 된 대회도 지난 인증 기록이므로 거르지 않는다
    fun findMyCertifiedRaces(memberId: Long): List<MyCertifiedRaceResponse> = queryFactory.select(
        QMyCertifiedRaceResponse(
            race.id,
            race.name,
            race.startAt,
            certificationRace.count(),
        ),
    )
        .from(certificationRace)
        .join(race).on(race.id.eq(certificationRace.raceId))
        .where(certificationRace.memberId.eq(memberId))
        .groupBy(race.id, race.name, race.startAt)
        .orderBy(race.startAt.asc(), race.id.asc())
        .fetch()

    // 회원 1명당 1행으로, 그 회원이 이 주차에 인증한 횟수를 돌려준다
    fun findMemberCertificationCountsInWeek(raceId: Long, weekNumber: Int): List<Long> =
        queryFactory.select(certificationRace.count())
            .from(certificationRace)
            .where(certificationRace.raceId.eq(raceId), certificationRace.weekNumber.eq(weekNumber))
            .groupBy(certificationRace.memberId)
            .fetch()

    /**
     * 대회마다 진행 중인 주차가 달라 (race_id, week_number) 조건을 OR 로 묶는다.
     * 예: {A=3, B=5} → (race_id = A and week_number = 3) or (race_id = B and week_number = 5)
     */
    fun findMemberCertificationCountsInWeeks(weekNumberByRaceId: Map<Long, Int>): List<RaceMemberCertificationCount> {
        if (weekNumberByRaceId.isEmpty()) {
            return emptyList()
        }
        val raceWeekCondition = weekNumberByRaceId
            .map { (raceId, weekNumber) ->
                certificationRace.raceId.eq(raceId).and(certificationRace.weekNumber.eq(weekNumber))
            }
            .reduce { condition, next -> condition.or(next) }

        return queryFactory
            .select(QRaceMemberCertificationCount(certificationRace.raceId, certificationRace.count()))
            .from(certificationRace)
            .where(raceWeekCondition)
            .groupBy(certificationRace.raceId, certificationRace.memberId)
            .fetch()
    }

    fun countCertifiedMembers(raceId: Long): Long =
        queryFactory
            .select(certificationRace.memberId.countDistinct())
            .from(certificationRace)
            .where(certificationRace.raceId.eq(raceId))
            .fetchOne() ?: 0

    fun findRaceCertificationIds(raceId: Long, pageable: Pageable): Page<Long> {
        val content = queryFactory
            .select(certificationRace.certificationId)
            .from(certificationRace)
            .where(certificationRace.raceId.eq(raceId))
            .orderBy(certificationRace.id.desc())
            .offset(pageable.offset)
            .limit(pageable.pageSize.toLong())
            .fetch()

        val total = queryFactory
            .select(certificationRace.count())
            .from(certificationRace)
            .where(certificationRace.raceId.eq(raceId))
            .fetchOne() ?: 0L

        return CustomPageImpl(content, pageable, total)
    }

    /** 여러 대회를 함께 인증해도 1건만 나오도록 certification_id 로 묶는다. id 가 클수록 최신이다. */
    fun findLatestCertificationIds(raceIds: List<Long>, excludedMemberId: Long?, limit: Long): List<Long> =
        queryFactory
            .select(certificationRace.certificationId)
            .from(certificationRace)
            .where(
                certificationRace.raceId.`in`(raceIds),
                excludedMemberId?.let { certificationRace.memberId.ne(it) },
            )
            .groupBy(certificationRace.certificationId)
            .orderBy(certificationRace.certificationId.desc())
            .limit(limit)
            .fetch()
}
