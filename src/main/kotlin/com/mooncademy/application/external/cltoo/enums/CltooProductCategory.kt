package com.mooncademy.application.external.cltoo.enums

import com.fasterxml.jackson.annotation.JsonEnumDefaultValue

// 상품 카테고리. 대회·런경기는 이 값이 아니라 categoryRace / categoryRunGyeongGi 플래그로 구분한다
enum class CltooProductCategory {
    RUN_TOUR,
    CL_TO_EDITION,
    RUNNER_CLASS,
    UNDEFINED,

    // cltoo 가 새 값을 추가했을 때 (ExternalApiClientFactory 의 READ_UNKNOWN_ENUM_VALUES_USING_DEFAULT_VALUE)
    @JsonEnumDefaultValue
    UNKNOWN,
}
