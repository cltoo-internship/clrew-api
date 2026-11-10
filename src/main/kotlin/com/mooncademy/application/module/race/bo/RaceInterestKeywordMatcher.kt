package com.mooncademy.application.module.race.bo

import com.mooncademy.application.module.member.enums.RunningKeyword
import com.mooncademy.application.module.race.dto.RaceSummaryResponse
import com.mooncademy.application.module.race.enums.RaceProductType

// 관심 키워드 여러 개는 하나라도 맞으면 통과(OR). 거리 키워드는 race.courses, 스타일 키워드는 race.product_type 으로 맞춘다
object RaceInterestKeywordMatcher {
    private val FIVE_KM_RANGE = 4.0..6.0
    private val TEN_KM_RANGE = 9.0..13.0
    private const val HALF_MIN_KM = 15.0
    private const val FULL_MIN_KM = 42.0

    private val COURSE_DISTANCE_REGEX = Regex("""(\d+(?:\.\d+)?)\s*k(?:m)?\b""", RegexOption.IGNORE_CASE)
    private val TRAIL_NAME_REGEX = Regex("트레일|trail", RegexOption.IGNORE_CASE)

    private val PRODUCT_TYPES_BY_STYLE_KEYWORD = mapOf(
        RunningKeyword.OVERSEAS_MARATHON_TRIP to RaceProductType.RUN_TOUR,
        RunningKeyword.DOMESTIC_RUN_TRIP to RaceProductType.RUN_GYEONG_GI_TRIP,
        RunningKeyword.THEMED_BRAND_RUN to RaceProductType.CL_TO_EDITION,
        RunningKeyword.GROUP_RUN to RaceProductType.RUN_GYEONG_GI_PACER,
        RunningKeyword.RUNNING_CLASS to RaceProductType.RUNNER_CLASS,
        RunningKeyword.OFFICIAL_RACE to RaceProductType.RACE,
        RunningKeyword.FAMILY_KIDS to RaceProductType.RUN_GYEONG_GI_EXPERIENCE,
    )

    fun matches(keywords: Collection<RunningKeyword>, race: RaceSummaryResponse): Boolean =
        keywords.any { matches(it, race) }

    private fun matches(keyword: RunningKeyword, race: RaceSummaryResponse): Boolean =
        when (keyword) {
            RunningKeyword.DISTANCE_5K -> race.courses.any { it == "FIVE_KM" || distanceKm(it)?.let { km -> km in FIVE_KM_RANGE } == true }
            RunningKeyword.DISTANCE_10K -> race.courses.any { it == "TEN_KM" || distanceKm(it)?.let { km -> km in TEN_KM_RANGE } == true }
            RunningKeyword.DISTANCE_HALF -> race.courses.any { it == "HALF" || (distanceKm(it) ?: 0.0) >= HALF_MIN_KM }
            RunningKeyword.DISTANCE_FULL -> race.courses.any { it == "FULL" || (distanceKm(it) ?: 0.0) >= FULL_MIN_KM }
            RunningKeyword.TRAIL_RUNNING -> TRAIL_NAME_REGEX.containsMatchIn(race.name)
            else -> race.productType == PRODUCT_TYPES_BY_STYLE_KEYWORD.getValue(keyword)
        }

    private fun distanceKm(course: String): Double? =
        COURSE_DISTANCE_REGEX.find(course)?.groupValues?.get(1)?.toDoubleOrNull()
}
