package com.mooncademy.application.module.community.service

import com.mooncademy.application.module.community.dto.BookmarkedRaceCommunityPostsResponse
import com.mooncademy.application.module.community.dto.MyCommentedPostResponse
import com.mooncademy.application.module.community.dto.MyCommunityActivityResponse
import com.mooncademy.application.module.community.dto.MyCommunityPostResponse
import com.mooncademy.application.module.community.repository.CommunityPostRepository
import com.mooncademy.application.module.community.repository.CommunityRepository
import com.mooncademy.application.module.race.bo.RaceBookmarkBo
import com.mooncademy.application.util.DateTimeUtils
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
class MyCommunityActivityService(
    private val communityRepository: CommunityRepository,
    private val communityPostRepository: CommunityPostRepository,
    private val raceBookmarkBo: RaceBookmarkBo,
) {
    @Transactional(readOnly = true)
    fun getMyCommunityActivity(memberId: Long): MyCommunityActivityResponse =
        MyCommunityActivityResponse(
            postCount = communityPostRepository.countMyActiveCommunityPosts(memberId),
            commentedPostCount = communityPostRepository.countMyActiveCommentedCommunityPosts(memberId),
        )

    @Transactional(readOnly = true)
    fun getMyCommunityPosts(memberId: Long, pageable: Pageable): Page<MyCommunityPostResponse> =
        communityPostRepository.findMyActiveCommunityPosts(memberId, pageable)

    @Transactional(readOnly = true)
    fun getMyCommentedCommunityPosts(memberId: Long, pageable: Pageable): Page<MyCommentedPostResponse> =
        communityPostRepository.findMyActiveCommentedCommunityPosts(memberId, pageable)

    /** 관심 등록한 대회 중 끝나지 않은 대회를 대회일 가까운 순으로, 커뮤니티마다 최신 글 최대 3개와 함께 */
    @Transactional(readOnly = true)
    fun getBookmarkedRaceCommunityPosts(memberId: Long): List<BookmarkedRaceCommunityPostsResponse> {
        val today = LocalDate.now(DateTimeUtils.SEOUL_ZONE)
        // raceBookmarkBo.findBookmarkedRaceChallengeInfos 는 끝난 대회를 뒤에 붙여 주므로 여기서 뺀다
        val bookmarkedRaces = raceBookmarkBo.findBookmarkedRaceChallengeInfos(memberId, today)
            .filter { !it.startAt.toLocalDate().isBefore(today) }
        if (bookmarkedRaces.isEmpty()) {
            return emptyList()
        }

        val communityIdByRaceId = communityRepository
            .findActiveCommunitiesByRaceIds(bookmarkedRaces.map { it.id })
            .associate { it.raceId to it.id!! }
        // communityPostRepository.findLatestCommunityPosts 가 최신순이라 커뮤니티별 목록도 최신순이다
        val communityPostsByCommunityId = communityPostRepository
            .findLatestCommunityPosts(communityIdByRaceId.values.toList(), LATEST_COMMUNITY_POST_LIMIT)
            .groupBy { it.communityId }

        // 커뮤니티가 없거나 삭제된 대회는 게시판이 없으므로 뺀다
        return bookmarkedRaces.mapNotNull { race ->
            communityIdByRaceId[race.id]?.let { communityId ->
                BookmarkedRaceCommunityPostsResponse(
                    raceId = race.id,
                    name = race.name,
                    startAt = race.startAt,
                    communityId = communityId,
                    communityPosts = communityPostsByCommunityId[communityId].orEmpty(),
                )
            }
        }
    }

    companion object {
        private const val LATEST_COMMUNITY_POST_LIMIT = 3
    }
}
