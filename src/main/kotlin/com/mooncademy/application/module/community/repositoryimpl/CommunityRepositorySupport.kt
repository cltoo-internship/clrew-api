package com.mooncademy.application.module.community.repositoryimpl

import com.mooncademy.application.module.community.dto.CommunityResponse
import com.mooncademy.application.module.community.dto.QCommunityResponse
import com.mooncademy.application.module.community.entity.QCommunity.community
import com.mooncademy.application.module.community.entity.QCommunityMember.communityMember
import com.querydsl.jpa.JPAExpressions
import com.querydsl.jpa.impl.JPAQueryFactory
import org.springframework.stereotype.Component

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
}
