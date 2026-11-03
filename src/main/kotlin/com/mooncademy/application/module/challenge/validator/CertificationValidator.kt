package com.mooncademy.application.module.challenge.validator

import com.mooncademy.application.module.challenge.bo.ChallengeSchedule
import com.mooncademy.application.module.challenge.dto.CertificationCardDesign
import com.mooncademy.application.module.challenge.entity.CertificationRace
import com.mooncademy.application.module.challenge.enums.CertificationTemplate
import com.mooncademy.application.module.challenge.enums.ChallengeMission
import com.mooncademy.application.module.challenge.exception.ChallengeException
import com.mooncademy.application.module.race.dto.RaceChallengeInfo
import com.mooncademy.application.module.race.exception.RaceException
import org.springframework.stereotype.Component
import org.springframework.web.multipart.MultipartFile
import java.time.LocalDate

@Component
class CertificationValidator {
    fun validateCard(card: CertificationCardDesign, image: MultipartFile?) {
        val valid = if (card.template == CertificationTemplate.PHOTO) {
            image != null && card.colorIndex == null && card.record != null
        } else {
            image == null &&
                card.record == null &&
                card.stickers.isEmpty() &&
                card.colorIndex != null &&
                card.colorIndex in 0 until card.template.colorCount
        }

        if (!valid) {
            throw ChallengeException.CertificationCardInvalidException()
        }
    }

    /** 모든 대회가 지금 인증할 수 있고 주차가 같은지 검사하고, 그 주차를 돌려준다. */
    fun validateSameOpenWeek(raceIds: List<Long>, races: List<RaceChallengeInfo>, today: LocalDate): Int {
        if (races.size != raceIds.size) {
            throw RaceException.RaceNotFoundException()
        }

        val weekNumbers = races.map { race ->
            val raceDate = race.startAt.toLocalDate()
            val weekNumber = ChallengeSchedule.findWeekNumber(raceDate, today)
                ?: throw ChallengeException.CertificationNotOpenException()
            // 8주차는 D-6 부터 표시하지만 인증은 대회 당일에만 받는다
            if (weekNumber == ChallengeMission.WEEK_8.weekNumber && raceDate != today) {
                throw ChallengeException.FinalWeekNotRaceDayException()
            }
            weekNumber
        }.distinct()

        return weekNumbers.singleOrNull() ?: throw ChallengeException.CertificationWeekMismatchException()
    }

    /** myCertificationRaces 는 선택한 대회들에 대한 이번 주 내 인증이다. */
    fun validateRemainingCertification(
        myCertificationRaces: List<CertificationRace>,
        mission: ChallengeMission,
        today: LocalDate,
    ) {
        if (myCertificationRaces.any { it.runDate == today }) {
            throw ChallengeException.CertificationRaceDuplicatedException()
        }

        val certificationCounts = myCertificationRaces.groupingBy { it.raceId }.eachCount().values
        if (certificationCounts.any { it >= mission.requiredCount }) {
            throw ChallengeException.WeekAlreadyAchievedException()
        }
    }
}
