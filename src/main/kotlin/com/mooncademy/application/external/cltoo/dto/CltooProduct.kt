package com.mooncademy.application.external.cltoo.dto

import com.mooncademy.application.external.cltoo.enums.CltooProductCategory
import com.mooncademy.application.external.cltoo.enums.CltooProductLanguage
import com.mooncademy.application.external.cltoo.enums.CltooProductStatus
import com.mooncademy.application.external.cltoo.enums.CltooRunGyeongGiCategory
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * GET /products 목록의 상품 한 건 (런투어·대회·클투 에디션·클러너 클래스·런경기 모두 상품이다).
 * 목록 화면에 필요한 필드만 받는다. description(HTML)·options·daysOfWeek 등은 필요해질 때 추가한다.
 */
data class CltooProduct(
    val id: Long,
    val title: String,
    val category: CltooProductCategory,
    val categoryRace: Boolean = false,
    val categoryRunGyeongGi: Boolean = false,
    val runGyeongGiCategory: CltooRunGyeongGiCategory = CltooRunGyeongGiCategory.UNDEFINED,
    val language: CltooProductLanguage,
    val status: CltooProductStatus,
    // FIRST_COME(선착순) / PARTICIPANT_SELECTION(참여자 선정형)
    val recruitType: String? = null,
    // cltoo 가 30000.0 처럼 소수로 내려준다 (KRW)
    val price: BigDecimal? = null,
    // DEPOSIT_PAYMENT 면 price 는 예약금
    val priceType: String? = null,
    val applyStartDate: LocalDate? = null,
    val applyEndDate: LocalDate? = null,
    val eventStartDate: LocalDate? = null,
    val eventEndDate: LocalDate? = null,
    val eventCity: String? = null,
    val eventNights: Int? = null,
    val eventDays: Int? = null,
    val contestName: String? = null,
    val contestDate: LocalDate? = null,
    val contestAddress: String? = null,
    // 출발확정 뱃지
    val departureConfirmed: Boolean = false,
    val minParticipants: Int = 0,
    // 0 이면 정원 표시 없음
    val maxParticipants: Int = 0,
    val usedQuantity: Int = 0,
    val totalQuantity: Int = 0,
    val courses: List<CltooProductCourse> = emptyList(),
    val images: List<CltooProductImage> = emptyList(),
    val tags: List<CltooProductTag> = emptyList(),
    val createdAt: LocalDateTime? = null,
    val updatedAt: LocalDateTime? = null,
)

data class CltooProductCourse(
    val id: Long,
    // FULL / HALF / TEN_KM / FIVE_KM / DIRECT(courseTypeCustom 에 직접 입력한 거리). 실제로는 null 이고 courseTypeCustom 만 오기도 한다
    val courseType: String? = null,
    val courseTypeCustom: String? = null,
)

// imageType = PRODUCT 가 카드 이미지
data class CltooProductImage(
    val id: Long,
    val imageType: String? = null,
    val imageUrl: String,
    val orderNum: Int? = null,
)

data class CltooProductTag(
    val id: Long,
    val name: String,
    val color: String? = null,
)
