package com.mooncademy.application.module.race.api.admin

import com.mooncademy.application.module.race.dto.RaceFetchResponse
import com.mooncademy.application.module.race.dto.RaceSummaryResponse
import com.mooncademy.application.module.race.dto.RaceUpdateRequest
import com.mooncademy.application.module.race.message.RaceMessage
import com.mooncademy.application.module.race.service.RaceFetchService
import com.mooncademy.application.module.race.service.RaceService
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Size
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/admin/races")
@Validated
class RaceAdminController(
    private val raceService: RaceService,
    private val raceFetchService: RaceFetchService,
) {
    @GetMapping
    fun getRaces(
        @RequestParam(required = false) @Size(max = 100) keyword: String?,
        @RequestParam(defaultValue = "0") @Min(0) page: Int,
        @RequestParam(defaultValue = "20") @Min(1) @Max(100) size: Int,
    ): ResponseEntity<ApiResponse<Page<RaceSummaryResponse>>> =
        ApiResponseUtil.readSuccess(
            data = raceService.getRacesForAdmin(keyword, PageRequest.of(page, size)),
            message = RaceMessage.GET_RACES_SUCCESS,
        )

    @PutMapping("/{raceId}")
    fun updateRace(
        @PathVariable raceId: Long,
        @Valid @RequestBody request: RaceUpdateRequest,
    ): ResponseEntity<ApiResponse<Nothing>> {
        raceService.updateRace(raceId, request)
        return ApiResponseUtil.updateSuccess(data = null, message = RaceMessage.UPDATE_RACE_SUCCESS)
    }

    @PostMapping("/fetch")
    fun fetchAndSaveRaces(): ResponseEntity<ApiResponse<RaceFetchResponse>> =
        ApiResponseUtil.success(message = RaceMessage.FETCH_RACES_SUCCESS, data = raceFetchService.fetchAndSaveRaces())
}
