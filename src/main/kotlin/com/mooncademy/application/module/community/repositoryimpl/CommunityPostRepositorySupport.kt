package com.mooncademy.application.module.community.repositoryimpl

import com.mooncademy.application.config.response.success.CustomPageImpl
import com.mooncademy.application.module.community.dto.CommunityPostDetailResponse
import com.mooncademy.application.module.community.dto.CommunityPostSummaryResponse
import com.mooncademy.application.module.community.dto.QCommunityPostDetailResponse
import com.mooncademy.application.module.community.dto.QCommunityPostSummaryResponse
import com.mooncademy.application.module.community.entity.QCommunity.community
import com.mooncademy.application.module.community.entity.QCommunityComment.communityComment
import com.mooncademy.application.module.community.entity.QCommunityPost.communityPost
import com.mooncademy.application.module.community.entity.QCommunityPostCategory.communityPostCategory
import com.mooncademy.application.module.member.entity.QMember.member
import com.querydsl.jpa.JPAExpressions
import com.querydsl.jpa.impl.JPAQueryFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Component

@Component
class CommunityPostRepositorySupport(
    private val queryFactory: JPAQueryFactory,
) {
    // 페이지 크기만큼의 행에만 붙는 스칼라 서브쿼리라 조인 + group by 대신 쓴다.
    private fun countActiveCommentsOfPost() =
        JPAExpressions
            .select(communityComment.count())
            .from(communityComment)
            .where(communityComment.communityPostId.eq(communityPost.id), communityComment.deletedAt.isNull)

    fun existsActiveCommunityPostInActiveCommunity(communityId: Long, communityPostId: Long): Boolean =
        queryFactory
            .selectOne()
            .from(communityPost)
            .join(community).on(community.id.eq(communityPost.communityId))
            .where(
                communityPost.id.eq(communityPostId),
                communityPost.communityId.eq(communityId),
                communityPost.deletedAt.isNull,
                community.deletedAt.isNull,
            )
            .fetchFirst() != null

    fun findActiveCommunityPostSummaries(
        communityId: Long,
        communityPostCategoryId: Long?,
        keyword: String?,
        pageable: Pageable,
    ): Page<CommunityPostSummaryResponse> {
        val conditions = arrayOf(
            communityPost.communityId.eq(communityId),
            communityPost.deletedAt.isNull,
            communityPostCategoryId?.let { communityPost.communityPostCategoryId.eq(it) },
            keyword?.let {
                communityPost.title.containsIgnoreCase(it).or(communityPostCategory.name.containsIgnoreCase(it))
            },
        )

        val content = queryFactory
            .select(
                QCommunityPostSummaryResponse(
                    communityPost.id,
                    communityPost.communityPostCategoryId,
                    communityPostCategory.name,
                    communityPost.title,
                    communityPost.memberId,
                    member.name,
                    communityPost.viewCount,
                    countActiveCommentsOfPost(),
                    communityPost.createdAt,
                ),
            )
            .from(communityPost)
            .leftJoin(communityPostCategory).on(communityPostCategory.id.eq(communityPost.communityPostCategoryId))
            .leftJoin(member).on(member.id.eq(communityPost.memberId))
            .where(*conditions)
            // IDENTITY id 는 insert 순서대로 커지므로 created_at 대신 id 로 최신순 정렬한다 (인덱스 community_id, id).
            .orderBy(communityPost.id.desc())
            .offset(pageable.offset)
            .limit(pageable.pageSize.toLong())
            .fetch()

        val total = queryFactory
            .select(communityPost.count())
            .from(communityPost)
            .leftJoin(communityPostCategory).on(communityPostCategory.id.eq(communityPost.communityPostCategoryId))
            .where(*conditions)
            .fetchOne() ?: 0L

        return CustomPageImpl(content, pageable, total)
    }

    fun findActiveCommunityPostDetail(communityId: Long, communityPostId: Long): CommunityPostDetailResponse? =
        queryFactory
            .select(
                QCommunityPostDetailResponse(
                    communityPost.id,
                    communityPost.communityId,
                    communityPost.communityPostCategoryId,
                    communityPostCategory.name,
                    communityPost.title,
                    communityPost.content,
                    communityPost.memberId,
                    member.name,
                    communityPost.viewCount,
                    countActiveCommentsOfPost(),
                    communityPost.createdAt,
                    communityPost.updatedAt,
                ),
            )
            .from(communityPost)
            .leftJoin(communityPostCategory).on(communityPostCategory.id.eq(communityPost.communityPostCategoryId))
            .leftJoin(member).on(member.id.eq(communityPost.memberId))
            .where(
                communityPost.id.eq(communityPostId),
                communityPost.communityId.eq(communityId),
                communityPost.deletedAt.isNull,
            )
            .fetchOne()
}
