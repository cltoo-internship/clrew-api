package com.mooncademy.application.module.community.repositoryimpl

import com.mooncademy.application.module.community.dto.CommunityCommentResponse
import com.mooncademy.application.module.community.dto.QCommunityCommentResponse
import com.mooncademy.application.module.community.entity.QCommunityComment.communityComment
import com.mooncademy.application.module.member.entity.QMember.member
import com.querydsl.jpa.impl.JPAQueryFactory
import org.springframework.stereotype.Component

@Component
class CommunityCommentRepositorySupport(
    private val queryFactory: JPAQueryFactory,
) {
    fun findActiveCommunityCommentsByCommunityPostId(communityPostId: Long): List<CommunityCommentResponse> =
        queryFactory
            .select(
                QCommunityCommentResponse(
                    communityComment.id,
                    communityComment.memberId,
                    member.name,
                    communityComment.content,
                    communityComment.createdAt,
                ),
            )
            .from(communityComment)
            .leftJoin(member).on(member.id.eq(communityComment.memberId))
            .where(communityComment.communityPostId.eq(communityPostId), communityComment.deletedAt.isNull)
            .orderBy(communityComment.id.asc())
            .fetch()
}
