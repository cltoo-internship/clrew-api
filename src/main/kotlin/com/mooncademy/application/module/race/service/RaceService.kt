package com.mooncademy.application.module.race.service

import com.mooncademy.application.config.response.success.CustomPageImpl
import com.mooncademy.application.module.community.bo.CommunityBo
import com.mooncademy.application.module.member.enums.RunningKeyword
import com.mooncademy.application.module.race.bo.RaceInterestKeywordMatcher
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
) {
    @Transactional(readOnly = true)
    fun getUpcomingRaces(
        keyword: String?,
        sort: RaceSort,
        interestKeywords: Set<RunningKeyword>,
        pageable: Pageable,
    ): Page<RaceSummaryResponse> {
        val trimmedKeyword = keyword?.trim()?.takeIf { it.isNotEmpty() }
        val today = LocalDate.now(DateTimeUtils.SEOUL_ZONE)
        // 추천 정렬은 접수 중인 대회만 내려 준다
        val openOnly = sort == RaceSort.RECOMMENDED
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
        return raceDetail.copy(bookmarkedByMe = bookmarkedByMe)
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
}
