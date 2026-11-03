package com.mooncademy.application.module.race.enums

import java.time.LocalDate
import java.time.LocalDateTime

// 대회 접수 상태. 저장하지 않고 접수 기간·대회일과 오늘 날짜로 계산한다
enum class RaceRegistrationStatus {
    UPCOMING,
    OPEN,
    CLOSING_SOON,
    CLOSED,
    FINISHED,
    ;

    companion object {
        private const val CLOSING_SOON_DAYS = 3L

        fun of(
            registrationStartDate: LocalDate?,
            registrationEndDate: LocalDate?,
            startAt: LocalDateTime,
            today: LocalDate,
        ): RaceRegistrationStatus =
            when {
                startAt.toLocalDate().isBefore(today) -> FINISHED
                registrationStartDate == null || registrationEndDate == null -> CLOSED
                today.isBefore(registrationStartDate) -> UPCOMING
                today.isAfter(registrationEndDate) -> CLOSED
                !today.plusDays(CLOSING_SOON_DAYS).isBefore(registrationEndDate) -> CLOSING_SOON
                else -> OPEN
            }
    }
}
