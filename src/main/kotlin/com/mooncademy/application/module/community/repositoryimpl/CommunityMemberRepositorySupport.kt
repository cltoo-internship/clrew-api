package com.mooncademy.application.module.community.repositoryimpl

import com.mooncademy.application.module.community.entity.QCommunity.community
import com.mooncademy.application.module.community.entity.QCommunityMember.communityMember
import com.querydsl.jpa.impl.JPAQueryFactory
import org.springframework.stereotype.Component

@Component
class CommunityMemberRepositorySupport(
    private val queryFactory: JPAQueryFactory,
) {
    /** 커뮤니티가 없거나 삭제됐으면 null, 있으면 그 회원의 참여 여부. community 기준 left join 이라 쿼리 한 번으로 둘을 구분한다. */
    fun findWhetherMemberJoinedActiveCommunity(communityId: Long, memberId: Long): Boolean? =
        queryFactory
            .select(community.id, communityMember.id)
            .from(community)
            .leftJoin(communityMember).on(
                communityMember.communityId.eq(community.id),
                communityMember.memberId.eq(memberId),
            )
            .where(community.id.eq(communityId), community.deletedAt.isNull)
            .fetchOne()
            ?.let { it.get(communityMember.id) != null }
}
