package com.mooncademy.application.external.cltoo.enums

import com.fasterxml.jackson.annotation.JsonEnumDefaultValue

// 런경기(경기도 러닝 사업) 상품 분류. 런경기 상품이 아니면 UNDEFINED
enum class CltooRunGyeongGiCategory {
    RUN_TRIP,
    PACER_31,
    EXPERIENCE,
    NEWS,
    UNDEFINED,

    // cltoo 가 새 값을 추가했을 때 (ExternalApiClientFactory 의 READ_UNKNOWN_ENUM_VALUES_USING_DEFAULT_VALUE)
    @JsonEnumDefaultValue
    UNKNOWN,
}
