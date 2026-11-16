package com.mooncademy.application.module.challenge.bo

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

// 대회일 기준 56일(7일 × 8주) 챌린지의 주차 계산
object ChallengeSchedule {
    private const val WEEK_COUNT = 8
    private const val DAYS_PER_WEEK = 7
    private const val CHALLENGE_DAYS = WEEK_COUNT * DAYS_PER_WEEK

    /**
     * 챌린지 기간(D-55 ~ 대회 당일) 밖이면 null. 8주차(D-6 ~ 대회 당일)도 다른 주차처럼 기간 안 아무 날이나 인증한다.
     * 예: 대회일 11.15, 오늘 10.27 → 19일 남음 → 8 - (19 / 7) = 6주차
     */
    fun findWeekNumber(raceDate: LocalDate, today: LocalDate): Int? {
        val daysLeft = ChronoUnit.DAYS.between(today, raceDate).toInt()
        if (daysLeft !in 0 until CHALLENGE_DAYS) {
            return null
        }
        return WEEK_COUNT - daysLeft / DAYS_PER_WEEK
    }

    /** 오늘 챌린지 기간 안에 있는 대회 중 대회일이 가장 늦은 날. 대회일이 오늘 ~ 이 날이면 챌린지가 진행 중이다. */
    fun findLatestRaceDateInChallenge(today: LocalDate): LocalDate =
        today.plusDays((CHALLENGE_DAYS - 1).toLong())

    fun findChallengeStartDate(raceDate: LocalDate): LocalDate =
        raceDate.minusDays((CHALLENGE_DAYS - 1).toLong())

    /** 러닝 인증과 인원 집계는 대회 당일 23:59 에 마감한다. */
    fun findCertificationClosedAt(raceDate: LocalDate): LocalDateTime =
        raceDate.atTime(23, 59)

    /** n주차 마지막 날. 예: 8주차는 대회 당일, 7주차는 D-7 */
    fun findWeekEndDate(raceDate: LocalDate, weekNumber: Int): LocalDate =
        raceDate.minusDays(((WEEK_COUNT - weekNumber) * DAYS_PER_WEEK).toLong())

    fun findWeekStartDate(raceDate: LocalDate, weekNumber: Int): LocalDate =
        findWeekEndDate(raceDate, weekNumber).minusDays((DAYS_PER_WEEK - 1).toLong())
}
