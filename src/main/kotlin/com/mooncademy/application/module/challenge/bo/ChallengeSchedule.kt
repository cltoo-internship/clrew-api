package com.mooncademy.application.module.challenge.bo

import java.time.LocalDate
import java.time.temporal.ChronoUnit

object ChallengeSchedule {
    private const val WEEK_COUNT = 8
    private const val DAYS_PER_WEEK = 7
    private const val CHALLENGE_DAYS = WEEK_COUNT * DAYS_PER_WEEK

    /**
     * 챌린지 기간(D-55 ~ 대회 당일) 밖이면 null.
     * 예: 대회일 11.15, 오늘 10.27 → 19일 남음 → 8 - (19 / 7) = 6주차
     */
    fun findWeekNumber(raceDate: LocalDate, today: LocalDate): Int? {
        val daysLeft = ChronoUnit.DAYS.between(today, raceDate).toInt()
        if (daysLeft !in 0 until CHALLENGE_DAYS) {
            return null
        }
        return WEEK_COUNT - daysLeft / DAYS_PER_WEEK
    }
}
