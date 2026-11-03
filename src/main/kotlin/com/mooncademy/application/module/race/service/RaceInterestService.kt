package com.mooncademy.application.module.race.service

import com.mooncademy.application.module.race.dto.MyRaceInterestResponse
import com.mooncademy.application.module.race.repository.RaceInterestRepository
import com.mooncademy.application.util.DateTimeUtils
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
class RaceInterestService(
    private val raceInterestRepository: RaceInterestRepository,
) {
    @Transactional(readOnly = true)
    fun getMyRaceInterests(memberId: Long): List<MyRaceInterestResponse> =
        raceInterestRepository.findMyRaceInterests(memberId, LocalDate.now(DateTimeUtils.SEOUL_ZONE))
}
