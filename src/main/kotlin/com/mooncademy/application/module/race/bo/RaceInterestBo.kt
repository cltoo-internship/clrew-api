package com.mooncademy.application.module.race.bo

import com.mooncademy.application.module.race.exception.RaceException
import com.mooncademy.application.module.race.repository.RaceInterestRepository
import com.mooncademy.application.module.race.repository.RaceRepository
import org.springframework.stereotype.Component

@Component
class RaceInterestBo(
    private val raceRepository: RaceRepository,
    private val raceInterestRepository: RaceInterestRepository,
) {
    /** 이미 관심 등록한 대회는 그대로 두고, 없거나 삭제된 대회가 하나라도 있으면 아무것도 넣지 않고 404 */
    fun addRaceInterests(memberId: Long, raceIds: Set<Long>) {
        if (raceIds.isEmpty()) return
        if (raceRepository.countActiveRacesByIds(raceIds) != raceIds.size.toLong()) {
            throw RaceException.RaceNotFoundException()
        }

        raceIds.forEach { raceInterestRepository.saveRaceInterestIgnoringDuplicate(memberId, it) }
    }
}
