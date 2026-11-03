package com.mooncademy.application.module.race.enums

// 대회(race) 행이 어떤 상품인지 (race.product_type). 클투 상품 유형을 옮긴 값이고, 관심 키워드 매칭에 쓴다
enum class RaceProductType {
    // 대회
    RACE,

    // 런투어 (해외 마라톤 여행)
    RUN_TOUR,

    // 스페셜런 · 클투 에디션
    CL_TO_EDITION,

    // 스페셜런 · 클러너 클래스
    RUNNER_CLASS,

    // 런경기 · 경기런트립
    RUN_GYEONG_GI_TRIP,

    // 런경기 · 경기페이서31 (기획의 "페이서런"에 가장 가까운 상품)
    RUN_GYEONG_GI_PACER,

    // 런경기 · 경기체험
    RUN_GYEONG_GI_EXPERIENCE,

    // 런경기 · 위에 없는 분류
    RUN_GYEONG_GI,

    // 어느 유형인지 알 수 없는 상품
    ETC,
}
