package com.mooncademy.application.module.challenge.service

import com.mooncademy.application.module.challenge.dto.MyCertifiedRacesResponse
import com.mooncademy.application.module.challenge.repository.CertificationRaceRepository
import com.mooncademy.application.util.DateTimeUtils
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
class MyChallengeService(
    private val certificationRaceRepository: CertificationRaceRepository,
) {
    /** 내가 한 번이라도 인증한 대회. 진행 중인 대회(대회일 가까운 순) 다음에 종료된 대회(최근 순)가 온다. */
    @Transactional(readOnly = true)
    fun getMyCertifiedRaces(memberId: Long): MyCertifiedRacesResponse {
        val today = LocalDate.now(DateTimeUtils.SEOUL_ZONE)
        // certificationRaceRepository.findMyCertifiedRaces 가 대회일 오름차순이라 종료된 대회만 뒤집으면 된다
        val (inProgressRaces, finishedRaces) = certificationRaceRepository.findMyCertifiedRaces(memberId)
            .partition { !it.startAt.toLocalDate().isBefore(today) }
        val races = inProgressRaces + finishedRaces.reversed()

        return MyCertifiedRacesResponse(
            totalCertificationCount = races.sumOf { it.myCertificationCount }, races = races,
        )
    }
}
