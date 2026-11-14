package com.mooncademy.application.module.race.repositoryimpl

import com.mooncademy.application.config.response.success.CustomPageImpl
import com.mooncademy.application.module.challenge.entity.QCertificationRace.certificationRace
import com.mooncademy.application.module.community.entity.QCommunity.community
import com.mooncademy.application.module.race.dto.QRaceChallengeInfo
import com.mooncademy.application.module.race.dto.QRaceDetailResponse
import com.mooncademy.application.module.race.dto.QRaceSummaryResponse
import com.mooncademy.application.module.race.dto.RaceChallengeInfo
import com.mooncademy.application.module.race.dto.RaceDetailResponse
import com.mooncademy.application.module.race.dto.RaceSummaryResponse
import com.mooncademy.application.module.race.entity.QRace.race
import com.mooncademy.application.module.race.entity.QRaceBookmark.raceBookmark
import com.mooncademy.application.module.race.enums.RaceSort
import com.querydsl.core.types.OrderSpecifier
import com.querydsl.core.types.dsl.BooleanExpression
import com.querydsl.core.types.dsl.Expressions
import com.querydsl.core.types.dsl.NumberExpression
import com.querydsl.jpa.JPAExpressions
import com.querydsl.jpa.impl.JPAQuery
import com.querydsl.jpa.impl.JPAQueryFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Component
import java.time.LocalDate

@Component
class RaceRepositorySupport(
    private val queryFactory: JPAQueryFactory,
) {
    fun findUpcomingRaceSummaries(
        keyword: String?,
        today: LocalDate,
        sort: RaceSort,
        openOnly: Boolean,
        pageable: Pageable,
    ): Page<RaceSummaryResponse> =
        findRaceSummaries(
            conditions = upcomingConditions(keyword, today, openOnly),
            orders = upcomingOrders(sort),
            pageable = pageable,
        )

    // 관심 키워드는 courses 문구를 SQL 로 거를 수 없어 서비스가 메모리에서 거르므로, 페이징 없이 모두 돌려준다
    fun findAllUpcomingRaceSummaries(
        keyword: String?,
        today: LocalDate,
        sort: RaceSort,
        openOnly: Boolean,
    ): List<RaceSummaryResponse> =
        selectRaceSummaries(upcomingConditions(keyword, today, openOnly), upcomingOrders(sort)).fetch()

    private fun upcomingConditions(keyword: String?, today: LocalDate, openOnly: Boolean): Array<BooleanExpression?> =
        arrayOf(
            race.deletedAt.isNull,
            race.startAt.goe(today.atStartOfDay()),
            containsKeyword(keyword),
            // 접수 중(OPEN · CLOSING_SOON): RaceRegistrationStatus.of 에서 접수 기간 안에 있고 대회가 안 끝난 경우
            if (openOnly) race.registrationStartDate.loe(today) else null,
            if (openOnly) race.registrationEndDate.goe(today) else null,
        )

    private fun upcomingOrders(sort: RaceSort): Array<OrderSpecifier<*>> =
        when (sort) {
            RaceSort.RECOMMENDED -> arrayOf(countBookmarkedMembersOfRace().desc(), race.startAt.asc(), race.id.asc())
            RaceSort.DDAY -> arrayOf(race.startAt.asc(), race.id.asc())
        }

    // 관리자용: 지난 대회까지 모두, 최근 대회부터
    fun findRaceSummaries(keyword: String?, pageable: Pageable): Page<RaceSummaryResponse> =
        findRaceSummaries(
            conditions = arrayOf(race.deletedAt.isNull, containsKeyword(keyword)),
            orders = arrayOf(race.startAt.desc(), race.id.desc()),
            pageable = pageable,
        )

    private fun containsKeyword(keyword: String?): BooleanExpression? =
        keyword?.let { race.name.containsIgnoreCase(it).or(race.location.containsIgnoreCase(it)) }

    private fun selectRaceSummaries(
        conditions: Array<BooleanExpression?>,
        orders: Array<OrderSpecifier<*>>,
    ): JPAQuery<RaceSummaryResponse> =
        queryFactory
            .select(
                QRaceSummaryResponse(
                    race.id,
                    race.name,
                    race.location,
                    race.startAt,
                    race.imageUrl,
                    race.registrationStartDate,
                    race.registrationEndDate,
                    countBookmarkedMembersOfRace(),
                    countCertifiedMembersOfRace(),
                    race.productType,
                    race.courses,
                ),
            )
            .from(race)
            .where(*conditions)
            .orderBy(*orders)

    private fun findRaceSummaries(
        conditions: Array<BooleanExpression?>,
        orders: Array<OrderSpecifier<*>>,
        pageable: Pageable,
    ): Page<RaceSummaryResponse> {
        val content = selectRaceSummaries(conditions, orders)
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
                    race.registrationUrl,
                    countBookmarkedMembersOfRace(),
                    countCertifiedMembersOfRace(),
                    community.id,
                    race.productType,
                    race.courses,
                ),
            )
            .from(race)
            .join(community).on(community.raceId.eq(race.id))
            .where(race.id.eq(raceId), race.deletedAt.isNull)
            .fetchOne()

    // 이 대회에 인증한 회원을 마지막 인증이 최근인 순으로 limit 명까지
    fun findRecentCertifiedMemberIds(raceId: Long, limit: Long): List<Long> =
        queryFactory
            .select(certificationRace.memberId)
            .from(certificationRace)
            .where(certificationRace.raceId.eq(raceId))
            .groupBy(certificationRace.memberId)
            .orderBy(certificationRace.id.max().desc())
            .limit(limit)
            .fetch()

    fun findActiveRaceChallengeInfos(raceIds: List<Long>): List<RaceChallengeInfo> =
        queryFactory
            .select(QRaceChallengeInfo(race.id, race.name, race.startAt))
            .from(race)
            .where(race.id.`in`(raceIds), race.deletedAt.isNull)
            .orderBy(race.startAt.asc(), race.id.asc())
            .fetch()

    fun findUpcomingRaceChallengeInfos(today: LocalDate): List<RaceChallengeInfo> =
        queryFactory
            .select(QRaceChallengeInfo(race.id, race.name, race.startAt))
            .from(race)
            .where(race.startAt.goe(today.atStartOfDay()), race.deletedAt.isNull)
            .orderBy(race.startAt.asc(), race.id.asc())
            .fetch()

    // 챌린지 기간(D-55 ~ 대회 당일)에 드는 대회: 대회일이 [fromDate, toDate] 인 대회
    fun findRaceChallengeInfosStartingBetween(fromDate: LocalDate, toDate: LocalDate): List<RaceChallengeInfo> =
        queryFactory
            .select(QRaceChallengeInfo(race.id, race.name, race.startAt))
            .from(race)
            .where(
                race.startAt.goe(fromDate.atStartOfDay()),
                race.startAt.lt(toDate.plusDays(1).atStartOfDay()),
                race.deletedAt.isNull,
            )
            .orderBy(race.startAt.asc(), race.id.asc())
            .fetch()

    // 지난 인증 기록을 보여 줄 때 쓰므로 soft delete 된 대회도 돌려준다
    fun findRaceChallengeInfoIncludingDeleted(raceId: Long): RaceChallengeInfo? =
        queryFactory
            .select(QRaceChallengeInfo(race.id, race.name, race.startAt))
            .from(race)
            .where(race.id.eq(raceId))
            .fetchOne()

    private fun countBookmarkedMembersOfRace(): NumberExpression<Long> =
        Expressions.asNumber(
            JPAExpressions.select(raceBookmark.count()).from(raceBookmark).where(raceBookmark.raceId.eq(race.id)),
        )

    // 대회가 끝난 뒤에도 값이 그대로라 끝난 대회에서는 최종 누적 인원이 된다
    private fun countCertifiedMembersOfRace(): NumberExpression<Long> =
        Expressions.asNumber(
            JPAExpressions.select(certificationRace.memberId.countDistinct())
                .from(certificationRace)
                .where(certificationRace.raceId.eq(race.id)),
        )

    fun countActiveRacesByIds(raceIds: Collection<Long>): Long =
        queryFactory
            .select(race.count())
            .from(race)
            .where(race.id.`in`(raceIds), race.deletedAt.isNull)
            .fetchOne() ?: 0L
}
