package com.mooncademy.application.module.race.service

import com.mooncademy.application.config.response.success.CustomPageImpl
import com.mooncademy.application.module.community.bo.CommunityBo
import com.mooncademy.application.module.member.bo.MemberBo
import com.mooncademy.application.module.member.enums.RunningKeyword
import com.mooncademy.application.module.race.bo.RaceInterestKeywordMatcher
import com.mooncademy.application.module.race.dto.RaceCertifiedMemberResponse
import com.mooncademy.application.module.race.dto.RaceDetailResponse
import com.mooncademy.application.module.race.dto.RaceSummaryResponse
import com.mooncademy.application.module.race.dto.RaceUpdateRequest
import com.mooncademy.application.module.race.entity.Race
import com.mooncademy.application.module.race.enums.RaceSort
import com.mooncademy.application.module.race.exception.RaceException
import com.mooncademy.application.module.race.repository.RaceBookmarkRepository
import com.mooncademy.application.module.race.repository.RaceRepository
import com.mooncademy.application.util.DateTimeUtils
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.LocalDateTime

@Service
class RaceService(
    private val raceRepository: RaceRepository,
    private val raceBookmarkRepository: RaceBookmarkRepository,
    private val communityBo: CommunityBo,
    private val memberBo: MemberBo,
) {
    @Transactional(readOnly = true)
    fun getUpcomingRaces(
        keyword: String?,
        sort: RaceSort,
        interestKeywords: Set<RunningKeyword>,
        openOnly: Boolean,
        pageable: Pageable,
    ): Page<RaceSummaryResponse> {
        val trimmedKeyword = keyword?.trim()?.takeIf { it.isNotEmpty() }
        val today = LocalDate.now(DateTimeUtils.SEOUL_ZONE)
        if (interestKeywords.isEmpty()) {
            return raceRepository.findUpcomingRaceSummaries(trimmedKeyword, today, sort, openOnly, pageable)
        }

        val matchedRaces = raceRepository.findAllUpcomingRaceSummaries(trimmedKeyword, today, sort, openOnly)
            .filter { RaceInterestKeywordMatcher.matches(interestKeywords, it) }
        return CustomPageImpl(
            matchedRaces.drop(pageable.offset.toInt()).take(pageable.pageSize),
            pageable,
            matchedRaces.size.toLong(),
        )
    }

    @Transactional(readOnly = true)
    fun getRaceDetail(raceId: Long, memberId: Long?): RaceDetailResponse {
        val raceDetail = raceRepository.findActiveRaceDetail(raceId) ?: throw RaceException.RaceNotFoundException()
        val bookmarkedByMe = memberId != null && raceBookmarkRepository.existsRaceBookmarkOfMember(memberId, raceId)
        val certifiedMemberIds = raceRepository.findRecentCertifiedMemberIds(raceId, RECENT_CERTIFIED_MEMBER_LIMIT)
        val memberNameById = memberBo.findMemberNames(certifiedMemberIds)
        return raceDetail.copy(
            bookmarkedByMe = bookmarkedByMe,
            certifiedMembers = certifiedMemberIds.map {
                RaceCertifiedMemberResponse(memberId = it, memberName = memberNameById[it])
            },
        )
    }

    @Transactional(readOnly = true)
    fun getRacesForAdmin(keyword: String?, pageable: Pageable): Page<RaceSummaryResponse> =
        raceRepository.findRaceSummaries(keyword?.trim()?.takeIf { it.isNotEmpty() }, pageable)

    @Transactional
    fun updateRace(raceId: Long, request: RaceUpdateRequest) {
        val race = raceRepository.findActiveRace(raceId) ?: throw RaceException.RaceNotFoundException()
        race.updateByAdmin(request, LocalDateTime.now(DateTimeUtils.SEOUL_ZONE))
    }

    @Transactional
    fun upsertRace(fetchedRace: Race) {
        val existingRace = raceRepository.findRaceBySourceAndSourceId(
            checkNotNull(fetchedRace.source),
            checkNotNull(fetchedRace.sourceId),
        )

        if (existingRace == null) {
            val raceId = raceRepository.saveRace(fetchedRace).id!!
            communityBo.createCommunity(raceId)
        } else if (existingRace.adminEditedAt == null) {
            existingRace.overwriteWith(fetchedRace)
        }
    }

    companion object {
        // 시안 E1 "N명이 함께 달리는 중!" 옆 겹친 프로필 3개
        private const val RECENT_CERTIFIED_MEMBER_LIMIT = 3L
    }
}
