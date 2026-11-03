package com.mooncademy.application.external.cltoo.dto

import com.mooncademy.application.external.cltoo.enums.CltooProductCategory
import com.mooncademy.application.external.cltoo.enums.CltooProductLanguage
import com.mooncademy.application.external.cltoo.enums.CltooProductStatus
import com.mooncademy.application.external.cltoo.enums.CltooRunGyeongGiCategory
import java.time.LocalDate

/**
 * GET /products 검색 조건. null·빈 리스트는 "필터 없음" 이라 쿼리에서 뺀다.
 * cltoo 는 중첩 필터를 점 표기 쿼리(searchFilter.category=RUN_TOUR)로, 리스트는 콤마로 받는다.
 * sorterXxx 는 true = 오름차순, false = 내림차순. 여러 개면 status → lexoRank → id 순서로 보낸다 (cltoo 사이트와 동일).
 */
data class CltooProductSearchQuery(
    val page: Int = 0,
    val size: Int = 100,
    val category: CltooProductCategory? = null,
    // true = 대회만, false = 대회 제외
    val categoryRace: Boolean? = null,
    // true = 런경기만, false = 런경기 제외
    val categoryRunGyeongGi: Boolean? = null,
    val runGyeongGiCategory: CltooRunGyeongGiCategory? = null,
    val language: CltooProductLanguage? = null,
    val statusList: List<CltooProductStatus> = emptyList(),
    // 제목 부분 일치
    val title: String? = null,
    // 행사일(eventStartDate) 또는 대회일(contestDate) 범위
    val eventOrContestStartDate: LocalDate? = null,
    val eventOrContestEndDate: LocalDate? = null,
    // true 면 접수중 상품 먼저
    val sorterStatus: Boolean? = null,
    // cltoo 어드민이 정한 노출 순서
    val sorterLexoRank: Boolean? = null,
    val sorterId: Boolean? = null,
) {
    fun toQueryParams(): Map<String, String> =
        buildMap {
            put("page", page.toString())
            // buildMap 안의 size 는 만드는 중인 Map 의 크기라 this 로 짚는다
            put("size", this@CltooProductSearchQuery.size.toString())
            category?.let { put("searchFilter.category", it.name) }
            categoryRace?.let { put("searchFilter.categoryRace", it.toString()) }
            categoryRunGyeongGi?.let { put("searchFilter.categoryRunGyeongGi", it.toString()) }
            runGyeongGiCategory?.let { put("searchFilter.runGyeongGiCategory", it.name) }
            language?.let { put("searchFilter.language", it.name) }
            if (statusList.isNotEmpty()) put("searchFilter.statusList", statusList.joinToString(",") { it.name })
            title?.takeIf { it.isNotBlank() }?.let { put("searchFilter.title", it) }
            eventOrContestStartDate?.let { put("dateRangeFilter.eventOrContestDate.startDate", it.toString()) }
            eventOrContestEndDate?.let { put("dateRangeFilter.eventOrContestDate.endDate", it.toString()) }
            sorterStatus?.let { put("sorter.status", it.toString()) }
            sorterLexoRank?.let { put("sorter.lexoRank", it.toString()) }
            sorterId?.let { put("sorter.id", it.toString()) }
        }
}
