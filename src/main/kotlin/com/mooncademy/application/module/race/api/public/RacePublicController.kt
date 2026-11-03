package com.mooncademy.application.module.race.api.public

import com.mooncademy.application.module.race.dto.RaceDetailResponse
import com.mooncademy.application.module.race.dto.RaceSummaryResponse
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
        @RequestParam(defaultValue = "0") @Min(0) page: Int,
        @RequestParam(defaultValue = "20") @Min(1) @Max(50) size: Int,
    ): ResponseEntity<ApiResponse<Page<RaceSummaryResponse>>> =
        ApiResponseUtil.readSuccess(
            data = raceService.getUpcomingRaces(keyword, PageRequest.of(page, size)),
            message = RaceMessage.GET_RACES_SUCCESS,
        )

    @GetMapping("/{raceId}")
    fun getRaceDetail(
        @PathVariable raceId: Long,
    ): ResponseEntity<ApiResponse<RaceDetailResponse>> =
        ApiResponseUtil.readSuccess(data = raceService.getRaceDetail(raceId), message = RaceMessage.GET_RACE_SUCCESS)
}
