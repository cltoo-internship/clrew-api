package com.mooncademy.application.module.race.api.public

import com.mooncademy.application.module.auth.dto.AuthenticatedMember
import com.mooncademy.application.module.member.enums.RunningKeyword
import com.mooncademy.application.module.member.enums.RunningPace
import com.mooncademy.application.module.race.dto.RaceDetailResponse
import com.mooncademy.application.module.race.dto.RaceSummaryResponse
import com.mooncademy.application.module.race.enums.RaceSort
import com.mooncademy.application.module.race.message.RaceMessage
import com.mooncademy.application.module.race.service.RaceService
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Size
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/public/races")
@Validated
class RacePublicController(
    private val raceService: RaceService,
) {
    @GetMapping
    fun getUpcomingRaces(
        @RequestParam(required = false) @Size(max = 100) keyword: String?,
        @RequestParam(defaultValue = "DDAY") sort: RaceSort,
        @RequestParam(required = false) interestKeywords: Set<RunningKeyword>?,
        // 접수 중인 대회만 받을지. 주지 않으면 추천 정렬일 때만 접수 중인 대회로 거른다 (홈 맞춤 추천)
        @RequestParam(required = false) openOnly: Boolean?,
        // 페이스별 대회 매칭 기준이 아직 없어 받기만 하고 거르는 데는 쓰지 않는다
        @RequestParam(required = false) runningPace: RunningPace?,
        @RequestParam(defaultValue = "0") @Min(0) page: Int,
        @RequestParam(defaultValue = "20") @Min(1) @Max(50) size: Int,
    ): ResponseEntity<ApiResponse<Page<RaceSummaryResponse>>> =
        ApiResponseUtil.readSuccess(
            data = raceService.getUpcomingRaces(
                keyword,
                sort,
                interestKeywords.orEmpty(),
                openOnly ?: (sort == RaceSort.RECOMMENDED),
                PageRequest.of(page, size),
            ),
            message = RaceMessage.GET_RACES_SUCCESS,
        )

    @GetMapping("/{raceId}")
    fun getRaceDetail(
        @AuthenticationPrincipal authenticatedMember: AuthenticatedMember?,
        @PathVariable raceId: Long,
    ): ResponseEntity<ApiResponse<RaceDetailResponse>> =
        ApiResponseUtil.readSuccess(
            data = raceService.getRaceDetail(raceId, authenticatedMember?.memberId),
            message = RaceMessage.GET_RACE_SUCCESS,
        )
}
