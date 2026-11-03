package com.mooncademy.application.module.race.api.admin

import com.mooncademy.application.module.race.dto.RaceFetchResponse
import com.mooncademy.application.module.race.message.RaceMessage
import com.mooncademy.application.module.race.service.RaceFetchService
import com.mooncademy.application.util.ApiResponse
import com.mooncademy.application.util.ApiResponseUtil
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/admin/races")
class RaceAdminController(
    private val raceFetchService: RaceFetchService,
) {
    @PostMapping("/fetch")
    fun fetchAndSaveRaces(): ResponseEntity<ApiResponse<RaceFetchResponse>> =
        ApiResponseUtil.success(message = RaceMessage.FETCH_RACES_SUCCESS, data = raceFetchService.fetchAndSaveRaces())
}
