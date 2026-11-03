package com.mooncademy.application.module.race.repositoryimpl

import com.mooncademy.application.config.response.success.CustomPageImpl
import com.mooncademy.application.module.community.entity.QCommunity.community
import com.mooncademy.application.module.race.dto.QRaceChallengeInfo
import com.mooncademy.application.module.race.dto.QRaceDetailResponse
import com.mooncademy.application.module.race.dto.QRaceSummaryResponse
import com.mooncademy.application.module.race.dto.RaceChallengeInfo
import com.mooncademy.application.module.race.dto.RaceDetailResponse
import com.mooncademy.application.module.race.dto.RaceSummaryResponse
import com.mooncademy.application.module.race.entity.QRace.race
import com.querydsl.jpa.impl.JPAQueryFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Component
import java.time.LocalDate

@Component
class RaceRepositorySupport(
    private val queryFactory: JPAQueryFactory,
) {
    fun findUpcomingRaceSummaries(keyword: String?, today: LocalDate, pageable: Pageable): Page<RaceSummaryResponse> {
        val conditions = arrayOf(
            race.deletedAt.isNull,
            race.startAt.goe(today.atStartOfDay()),
            keyword?.let { race.name.containsIgnoreCase(it).or(race.location.containsIgnoreCase(it)) },
        )

        val content = queryFactory
            .select(
                QRaceSummaryResponse(
                    race.id,
                    race.name,
                    race.location,
                    race.startAt,
                    race.imageUrl,
                    race.registrationStartDate,
                    race.registrationEndDate,
                ),
            )
            .from(race)
            .where(*conditions)
            .orderBy(race.startAt.asc(), race.id.asc())
            .offset(pageable.offset)
            .limit(pageable.pageSize.toLong())
            .fetch()

        val total = queryFactory
            .select(race.count())
            .from(race)
            .where(*conditions)
            .fetchOne() ?: 0L

        return CustomPageImpl(content, pageable, total)
    }

    fun findActiveRaceDetail(raceId: Long): RaceDetailResponse? =
        queryFactory
            .select(
                QRaceDetailResponse(
                    race.id,
                    race.name,
                    race.location,
                    race.startAt,
                    race.imageUrl,
                    race.registrationStartDate,
                    race.registrationEndDate,
                    community.id,
                ),
            )
            .from(race)
            .join(community).on(community.raceId.eq(race.id))
            .where(race.id.eq(raceId), race.deletedAt.isNull)
            .fetchOne()

    fun findActiveRaceChallengeInfos(raceIds: List<Long>): List<RaceChallengeInfo> =
        queryFactory
            .select(QRaceChallengeInfo(race.id, race.name, race.shortName, race.startAt))
            .from(race)
            .where(race.id.`in`(raceIds), race.deletedAt.isNull)
            .orderBy(race.startAt.asc(), race.id.asc())
            .fetch()

    fun findUpcomingRaceChallengeInfos(today: LocalDate): List<RaceChallengeInfo> =
        queryFactory
            .select(QRaceChallengeInfo(race.id, race.name, race.shortName, race.startAt))
            .from(race)
            .where(race.startAt.goe(today.atStartOfDay()), race.deletedAt.isNull)
            .orderBy(race.startAt.asc(), race.id.asc())
            .fetch()

    // 지난 인증 기록을 보여 줄 때 쓰므로 soft delete 된 대회도 돌려준다
    fun findRaceChallengeInfoIncludingDeleted(raceId: Long): RaceChallengeInfo? =
        queryFactory
            .select(QRaceChallengeInfo(race.id, race.name, race.shortName, race.startAt))
            .from(race)
            .where(race.id.eq(raceId))
            .fetchOne()
}
