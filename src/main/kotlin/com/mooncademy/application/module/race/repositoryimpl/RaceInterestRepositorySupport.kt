package com.mooncademy.application.module.race.repositoryimpl

import com.mooncademy.application.module.race.dto.MyRaceInterestResponse
import com.mooncademy.application.module.race.dto.QMyRaceInterestResponse
import com.mooncademy.application.module.race.entity.QRace.race
import com.mooncademy.application.module.race.entity.QRaceInterest.raceInterest
import com.querydsl.core.types.dsl.CaseBuilder
import com.querydsl.jpa.impl.JPAQueryFactory
import org.springframework.stereotype.Component
import java.time.LocalDate

@Component
class RaceInterestRepositorySupport(
    private val queryFactory: JPAQueryFactory,
) {
    fun findMyRaceInterests(memberId: Long, today: LocalDate): List<MyRaceInterestResponse> {
        val endedLast = CaseBuilder()
            .`when`(race.startAt.lt(today.atStartOfDay())).then(1)
            .otherwise(0)

        return queryFactory
            .select(QMyRaceInterestResponse(race.id, race.name, race.startAt))
            .from(raceInterest)
            .join(race).on(race.id.eq(raceInterest.raceId))
            .where(raceInterest.memberId.eq(memberId), race.deletedAt.isNull)
            .orderBy(endedLast.asc(), race.startAt.asc(), race.id.asc())
            .fetch()
    }
}
