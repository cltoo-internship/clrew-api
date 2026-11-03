package com.mooncademy.application.module.community.repositoryimpl

import com.mooncademy.application.module.community.dto.CommunityResponse
import com.mooncademy.application.module.community.dto.QCommunityResponse
import com.mooncademy.application.module.community.entity.QCommunity.community
import com.mooncademy.application.module.community.entity.QCommunityMember.communityMember
import com.mooncademy.application.module.race.entity.QRace.race
import com.querydsl.jpa.JPAExpressions
import com.querydsl.jpa.impl.JPAQueryFactory
import org.springframework.stereotype.Component
import java.time.LocalDateTime

@Component
class CommunityRepositorySupport(
    private val queryFactory: JPAQueryFactory,
) {
    fun findActiveCommunityByRaceId(raceId: Long): CommunityResponse? =
        queryFactory
            .select(
                QCommunityResponse(
                    community.id,
                    community.raceId,
                    JPAExpressions
                        .select(communityMember.count())
                        .from(communityMember)
                        .where(communityMember.communityId.eq(community.id)),
                ),
            )
            .from(community)
            .where(community.raceId.eq(raceId), community.deletedAt.isNull)
            .fetchOne()

    fun findActiveRaceStartAtByCommunityId(communityId: Long): LocalDateTime? =
        queryFactory
            .select(race.startAt)
            .from(community)
            .join(race).on(race.id.eq(community.raceId))
            .where(community.id.eq(communityId), community.deletedAt.isNull, race.deletedAt.isNull)
            .fetchOne()
}
