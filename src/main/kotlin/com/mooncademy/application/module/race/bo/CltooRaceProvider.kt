package com.mooncademy.application.module.race.bo

import com.mooncademy.application.config.response.error.DirectLogger
import com.mooncademy.application.external.cltoo.CltooClient
import com.mooncademy.application.external.cltoo.dto.CltooProduct
import com.mooncademy.application.external.cltoo.dto.CltooProductSearchQuery
import com.mooncademy.application.external.cltoo.enums.CltooProductCategory
import com.mooncademy.application.external.cltoo.enums.CltooProductLanguage
import com.mooncademy.application.external.cltoo.enums.CltooRunGyeongGiCategory
import com.mooncademy.application.module.race.entity.Race
import com.mooncademy.application.module.race.enums.RaceProductType
import com.mooncademy.application.module.race.enums.RaceSource
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

@Component
class CltooRaceProvider(
    private val cltooClient: CltooClient,
    @Value("\${app.external.cltoo.site-url}") private val cltooSiteUrl: String,
) : RaceProvider {
    override fun fetchRaces(): List<Race> =
        PRODUCT_QUERIES
            .flatMap(::fetchAllPages)
            .distinctBy { it.id }
            .filterNot { it.runGyeongGiCategory == CltooRunGyeongGiCategory.NEWS }
            .mapNotNull { it.toRaceOrNull() }

    private fun fetchAllPages(query: CltooProductSearchQuery): List<CltooProduct> {
        val firstPage = cltooClient.getProducts(query)
        return firstPage.content +
            (1 until firstPage.totalPages).flatMap { page -> cltooClient.getProducts(query.copy(page = page)).content }
    }

    // 일정이 없는 상품은 대회 목록 · D-day 에 놓을 수 없어 건너뛴다
    private fun CltooProduct.toRaceOrNull(): Race? {
        val startDate = contestDate ?: eventStartDate
        if (startDate == null) {
            DirectLogger.logNonThrowingInfo("클투 상품 건너뜀: 일정 없음. productId=$id, title=$title")
            return null
        }
        return Race(
            name = contestName?.takeIf { it.isNotBlank() } ?: title,
            location = listOfNotNull(contestAddress, eventCity).firstOrNull { it.isNotBlank() }.orEmpty(),
            startAt = startDate.atStartOfDay(),
            imageUrl = images
                .filter { it.imageType == PRODUCT_IMAGE_TYPE }
                .minByOrNull { it.orderNum ?: Int.MAX_VALUE }
                ?.imageUrl,
            registrationStartDate = applyStartDate,
            registrationEndDate = applyEndDate,
            registrationUrl = "$cltooSiteUrl/ko/product/$id",
            source = RaceSource.CLTOO,
            sourceId = id,
            productType = toProductType(),
            courses = Race.joinCourses(toCourses()),
        )
    }

    private fun CltooProduct.toProductType(): RaceProductType =
        when {
            categoryRace -> RaceProductType.RACE
            categoryRunGyeongGi -> when (runGyeongGiCategory) {
                CltooRunGyeongGiCategory.RUN_TRIP -> RaceProductType.RUN_GYEONG_GI_TRIP
                CltooRunGyeongGiCategory.PACER_31 -> RaceProductType.RUN_GYEONG_GI_PACER
                CltooRunGyeongGiCategory.EXPERIENCE -> RaceProductType.RUN_GYEONG_GI_EXPERIENCE
                else -> RaceProductType.RUN_GYEONG_GI
            }
            category == CltooProductCategory.RUN_TOUR -> RaceProductType.RUN_TOUR
            category == CltooProductCategory.CL_TO_EDITION -> RaceProductType.CL_TO_EDITION
            category == CltooProductCategory.RUNNER_CLASS -> RaceProductType.RUNNER_CLASS
            else -> RaceProductType.ETC
        }

    // 정해진 거리(FULL · HALF · TEN_KM · FIVE_KM)는 그 값으로, 직접 입력한 거리는 문구 그대로 남긴다
    private fun CltooProduct.toCourses(): List<String> =
        courses.mapNotNull { course ->
            course.courseType?.takeIf { it in STANDARD_COURSE_TYPES }
                ?: course.courseTypeCustom?.trim()?.takeIf { it.isNotEmpty() }
        }

    companion object {
        private const val PAGE_SIZE = 500

        private const val PRODUCT_IMAGE_TYPE = "PRODUCT"

        private val STANDARD_COURSE_TYPES = setOf("FULL", "HALF", "TEN_KM", "FIVE_KM")

        // 런경기 상품은 언어 구분 없이 내려와서 언어 필터 없이 따로 받는다 (클투 사이트와 같은 조건)
        private val PRODUCT_QUERIES = listOf(
            CltooProductSearchQuery(size = PAGE_SIZE, categoryRunGyeongGi = false, language = CltooProductLanguage.KOREAN),
            CltooProductSearchQuery(size = PAGE_SIZE, categoryRunGyeongGi = true, categoryRace = false),
        )
    }
}
