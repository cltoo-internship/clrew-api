package com.mooncademy.application.module.race.service

import com.mooncademy.application.module.race.bo.RaceBookmarkBo
import com.mooncademy.application.module.race.dto.MyBookmarkedRaceResponse
import com.mooncademy.application.module.race.repository.RaceBookmarkRepository
import com.mooncademy.application.util.DateTimeUtils
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
class RaceBookmarkService(
    private val raceBookmarkBo: RaceBookmarkBo,
    private val raceBookmarkRepository: RaceBookmarkRepository,
) {
    @Transactional(readOnly = true)
    fun getBookmarkedRacesOfMember(memberId: Long): List<MyBookmarkedRaceResponse> =
        raceBookmarkRepository.findBookmarkedRacesOfMember(memberId, LocalDate.now(DateTimeUtils.SEOUL_ZONE))

    /** 이미 관심 등록한 대회면 그대로 성공 처리한다. */
    @Transactional
    fun bookmarkRaceForMember(memberId: Long, raceId: Long) {
        raceBookmarkBo.bookmarkRacesForMember(memberId, setOf(raceId))
    }

    /** 관심 등록하지 않은 대회여도 그대로 성공 처리한다. */
    @Transactional
    fun unbookmarkRaceForMember(memberId: Long, raceId: Long) {
        raceBookmarkRepository.deleteRaceBookmarkOfMember(memberId, raceId)
    }
}
