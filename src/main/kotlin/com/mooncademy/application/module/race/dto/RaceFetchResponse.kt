package com.mooncademy.application.module.race.dto

data class RaceFetchResponse(
    val fetchedCount: Int = 0,
    val failedCount: Int = 0,
) {
    operator fun plus(other: RaceFetchResponse): RaceFetchResponse =
        RaceFetchResponse(fetchedCount + other.fetchedCount, failedCount + other.failedCount)
}
