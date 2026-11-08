package com.mooncademy.application.module.race.bo

import com.mooncademy.application.module.race.dto.RaceChallengeInfo
import com.mooncademy.application.module.race.exception.RaceException
import com.mooncademy.application.module.race.repository.RaceBookmarkRepository
import com.mooncademy.application.module.race.repository.RaceRepository
import org.springframework.stereotype.Component
import java.time.LocalDate

@Component
class RaceBookmarkBo(
    private val raceRepository: RaceRepository,
    private val raceBookmarkRepository: RaceBookmarkRepository,
) {
    /** 이미 관심 등록한 대회는 그대로 두고, 없거나 삭제된 대회가 하나라도 있으면 아무것도 넣지 않고 404 */
    fun bookmarkRacesForMember(memberId: Long, raceIds: Set<Long>) {
        if (raceIds.isEmpty()) return
        if (raceRepository.countActiveRacesByIds(raceIds) != raceIds.size.toLong()) {
            throw RaceException.RaceNotFoundException()
        }

        raceIds.forEach { raceBookmarkRepository.saveRaceBookmarkIgnoringDuplicate(memberId, it) }
    }

    /** 관심 등록한 대회(삭제된 대회 제외). 끝나지 않은 대회가 대회일 순으로 앞에, 끝난 대회가 뒤에 온다. */
    fun findBookmarkedRaceChallengeInfos(memberId: Long, today: LocalDate): List<RaceChallengeInfo> =
        raceBookmarkRepository.findBookmarkedRacesOfMember(memberId, today)
            .map { RaceChallengeInfo(id = it.raceId, name = it.name, startAt = it.startAt) }
}
