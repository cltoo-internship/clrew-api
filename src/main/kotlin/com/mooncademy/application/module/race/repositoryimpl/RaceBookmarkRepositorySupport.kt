package com.mooncademy.application.module.race.repositoryimpl

import com.mooncademy.application.module.race.dto.MyBookmarkedRaceResponse
import com.mooncademy.application.module.race.dto.QMyBookmarkedRaceResponse
import com.mooncademy.application.module.race.entity.QRace.race
import com.mooncademy.application.module.race.entity.QRaceBookmark.raceBookmark
import com.querydsl.core.types.dsl.CaseBuilder
import com.querydsl.jpa.impl.JPAQueryFactory
import org.springframework.stereotype.Component
import java.time.LocalDate

@Component
class RaceBookmarkRepositorySupport(
    private val queryFactory: JPAQueryFactory,
) {
    fun findBookmarkedRacesOfMember(memberId: Long, today: LocalDate): List<MyBookmarkedRaceResponse> {
        val endedLast = CaseBuilder()
            .`when`(race.startAt.lt(today.atStartOfDay())).then(1)
            .otherwise(0)

        return queryFactory
            .select(QMyBookmarkedRaceResponse(race.id, race.name, race.startAt))
            .from(raceBookmark)
            .join(race).on(race.id.eq(raceBookmark.raceId))
            .where(raceBookmark.memberId.eq(memberId), race.deletedAt.isNull)
            .orderBy(endedLast.asc(), race.startAt.asc(), race.id.asc())
            .fetch()
    }
}
