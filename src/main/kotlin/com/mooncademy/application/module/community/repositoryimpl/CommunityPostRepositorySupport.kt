package com.mooncademy.application.module.community.repositoryimpl

import com.mooncademy.application.config.response.success.CustomPageImpl
import com.mooncademy.application.module.community.dto.CommunityPostDetailResponse
import com.mooncademy.application.module.community.dto.CommunityPostFeedResponse
import com.mooncademy.application.module.community.dto.CommunityPostSummaryResponse
import com.mooncademy.application.module.community.dto.LatestCommunityPostResponse
import com.mooncademy.application.module.community.dto.MyCommentedPostResponse
import com.mooncademy.application.module.community.dto.MyCommunityPostResponse
import com.mooncademy.application.module.community.dto.QCommunityPostDetailResponse
import com.mooncademy.application.module.community.dto.QCommunityPostFeedResponse
import com.mooncademy.application.module.community.dto.QCommunityPostSummaryResponse
import com.mooncademy.application.module.community.dto.QLatestCommunityPostResponse
import com.mooncademy.application.module.community.dto.QMyCommentedPostResponse
import com.mooncademy.application.module.community.dto.QMyCommunityPostResponse
import com.mooncademy.application.module.community.entity.QCommunity.community
import com.mooncademy.application.module.community.entity.QCommunityComment
import com.mooncademy.application.module.community.entity.QCommunityComment.communityComment
import com.mooncademy.application.module.community.entity.QCommunityPost.communityPost
import com.mooncademy.application.module.community.entity.QCommunityPostCategory.communityPostCategory
import com.mooncademy.application.module.member.entity.QMember.member
import com.mooncademy.application.module.race.entity.QRace.race
import com.mooncademy.application.module.race.entity.QRaceBookmark.raceBookmark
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

    // 끝난 대회의 글도 포함한다. memberId 가 있으면 그 회원이 관심 등록한 대회의 글만 남긴다
    fun findActiveCommunityPostFeeds(
        raceId: Long?,
        bookmarkedMemberId: Long?,
        categoryName: String?,
        pageable: Pageable,
    ): Page<CommunityPostFeedResponse> {
        val conditions = arrayOf(
            communityPost.deletedAt.isNull,
            community.deletedAt.isNull,
            race.deletedAt.isNull,
            raceId?.let { race.id.eq(it) },
            categoryName?.let { communityPostCategory.name.eq(it) },
            bookmarkedMemberId?.let {
                JPAExpressions
                    .selectOne()
                    .from(raceBookmark)
                    .where(raceBookmark.raceId.eq(race.id), raceBookmark.memberId.eq(it))
                    .exists()
            },
        )

        val content = queryFactory
            .select(
                QCommunityPostFeedResponse(
                    communityPost.id,
                    race.id,
                    race.name,
                    race.startAt,
                    communityPost.communityId,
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
            .join(community).on(community.id.eq(communityPost.communityId))
            .join(race).on(race.id.eq(community.raceId))
            .leftJoin(communityPostCategory).on(communityPostCategory.id.eq(communityPost.communityPostCategoryId))
            .leftJoin(member).on(member.id.eq(communityPost.memberId))
            .where(*conditions)
            .orderBy(communityPost.createdAt.desc(), communityPost.id.desc())
            .offset(pageable.offset)
            .limit(pageable.pageSize.toLong())
            .fetch()

        val total = queryFactory
            .select(communityPost.count())
            .from(communityPost)
            .join(community).on(community.id.eq(communityPost.communityId))
            .join(race).on(race.id.eq(community.raceId))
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

    // communityPostIds 는 communityPostJpaRepository.findLatestCommunityPostIds 결과라 커뮤니티마다 최대 3행이다
    fun findLatestCommunityPosts(communityPostIds: List<Long>): List<LatestCommunityPostResponse> =
        queryFactory
            .select(
                QLatestCommunityPostResponse(
                    communityPost.id,
                    communityPost.communityId,
                    communityPost.title,
                    countActiveCommentsOfPost(),
                ),
            )
            .from(communityPost)
            .where(communityPost.id.`in`(communityPostIds))
            .orderBy(communityPost.id.desc())
            .fetch()

    private fun isMyActiveCommunityPost(memberId: Long) =
        arrayOf(communityPost.memberId.eq(memberId), communityPost.deletedAt.isNull, community.deletedAt.isNull)

    private fun isMyActiveCommentOnActiveCommunityPost(memberId: Long) =
        arrayOf(
            myComment.memberId.eq(memberId),
            myComment.deletedAt.isNull,
            communityPost.deletedAt.isNull,
            community.deletedAt.isNull,
        )

    fun countMyActiveCommunityPosts(memberId: Long): Long =
        queryFactory
            .select(communityPost.count())
            .from(communityPost)
            .join(community).on(community.id.eq(communityPost.communityId))
            .where(*isMyActiveCommunityPost(memberId))
            .fetchOne() ?: 0L

    fun countMyActiveCommentedCommunityPosts(memberId: Long): Long =
        queryFactory
            .select(myComment.communityPostId.countDistinct())
            .from(myComment)
            .join(communityPost).on(communityPost.id.eq(myComment.communityPostId))
            .join(community).on(community.id.eq(communityPost.communityId))
            .where(*isMyActiveCommentOnActiveCommunityPost(memberId))
            .fetchOne() ?: 0L

    fun findMyActiveCommunityPosts(memberId: Long, pageable: Pageable): Page<MyCommunityPostResponse> {
        val content = queryFactory
            .select(
                QMyCommunityPostResponse(
                    communityPost.id,
                    communityPost.communityId,
                    community.raceId,
                    race.name,
                    communityPostCategory.name,
                    communityPost.title,
                    communityPost.content.substring(0, CONTENT_PREVIEW_LENGTH),
                    countActiveCommentsOfPost(),
                    communityPost.createdAt,
                ),
            )
            .from(communityPost)
            .join(community).on(community.id.eq(communityPost.communityId))
            .leftJoin(race).on(race.id.eq(community.raceId))
            .leftJoin(communityPostCategory).on(communityPostCategory.id.eq(communityPost.communityPostCategoryId))
            .where(*isMyActiveCommunityPost(memberId))
            .orderBy(communityPost.id.desc())
            .offset(pageable.offset)
            .limit(pageable.pageSize.toLong())
            .fetch()

        return CustomPageImpl(content, pageable, countMyActiveCommunityPosts(memberId))
    }

    fun findMyActiveCommentedCommunityPosts(memberId: Long, pageable: Pageable): Page<MyCommentedPostResponse> {
        val content = queryFactory
            .select(
                QMyCommentedPostResponse(
                    communityPost.id,
                    communityPost.communityId,
                    community.raceId,
                    race.name,
                    communityPostCategory.name,
                    communityPost.title,
                    communityPost.content.substring(0, CONTENT_PREVIEW_LENGTH),
                    countActiveCommentsOfPost(),
                    communityPost.createdAt,
                    myComment.id,
                    myComment.content,
                    myComment.createdAt,
                ),
            )
            .from(myComment)
            .join(communityPost).on(communityPost.id.eq(myComment.communityPostId))
            .join(community).on(community.id.eq(communityPost.communityId))
            .leftJoin(race).on(race.id.eq(community.raceId))
            .leftJoin(communityPostCategory).on(communityPostCategory.id.eq(communityPost.communityPostCategoryId))
            .where(
                *isMyActiveCommentOnActiveCommunityPost(memberId),
                // 글마다 한 행만 남기려고 그 글에 내가 단 댓글 중 가장 최근(id 최대) 것만 고른다.
                myComment.id.eq(
                    JPAExpressions
                        .select(latestMyComment.id.max())
                        .from(latestMyComment)
                        .where(
                            latestMyComment.communityPostId.eq(myComment.communityPostId),
                            latestMyComment.memberId.eq(memberId),
                            latestMyComment.deletedAt.isNull,
                        ),
                ),
            )
            .orderBy(myComment.id.desc())
            .offset(pageable.offset)
            .limit(pageable.pageSize.toLong())
            .fetch()

        return CustomPageImpl(content, pageable, countMyActiveCommentedCommunityPosts(memberId))
    }

    companion object {
        const val CONTENT_PREVIEW_LENGTH = 100

        // communityComment 기본 alias 는 countActiveCommentsOfPost 서브쿼리가 쓰므로 내 댓글용 alias 를 따로 둔다.
        private val myComment = QCommunityComment("myComment")
        private val latestMyComment = QCommunityComment("latestMyComment")
    }
}
