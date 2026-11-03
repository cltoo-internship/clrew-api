package com.mooncademy.application.module.challenge.repositoryimpl

import com.mooncademy.application.config.response.success.CustomPageImpl
import com.mooncademy.application.module.challenge.dto.MyCertifiedRaceResponse
import com.mooncademy.application.module.challenge.dto.QMyCertifiedRaceResponse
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
}
