package com.mooncademy.application.external.cltoo.enums

import com.fasterxml.jackson.annotation.JsonEnumDefaultValue

// 상품 모집 상태 (오픈예정 / 접수중 / 모집 마감)
enum class CltooProductStatus {
    COMING_SOON,
    OPEN,
    CLOSED,
    UNDEFINED,

    // cltoo 가 새 값을 추가했을 때 (ExternalApiClientFactory 의 READ_UNKNOWN_ENUM_VALUES_USING_DEFAULT_VALUE)
    @JsonEnumDefaultValue
    UNKNOWN,
}
