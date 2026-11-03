package com.mooncademy.application.module.challenge.repositoryimpl

import com.mooncademy.application.module.challenge.dto.MyCertifiedRaceResponse
import com.mooncademy.application.module.challenge.dto.QMyCertifiedRaceResponse
import com.mooncademy.application.module.challenge.entity.QCertificationRace.certificationRace
import com.mooncademy.application.module.race.entity.QRace.race
import com.querydsl.jpa.impl.JPAQueryFactory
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
}
