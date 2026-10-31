package com.mooncademy.application.external.cltoo.enums

import com.fasterxml.jackson.annotation.JsonEnumDefaultValue

// 상품 언어. 한국어·영어 상품은 서로 다른 상품이다
enum class CltooProductLanguage {
    KOREAN,
    ENGLISH,
    UNDEFINED,

    // cltoo 가 새 값을 추가했을 때 (ExternalApiClientFactory 의 READ_UNKNOWN_ENUM_VALUES_USING_DEFAULT_VALUE)
    @JsonEnumDefaultValue
    UNKNOWN,
}
