package com.mooncademy.application.module.challenge.dto

data class HomeCertificationFeedResponse(
    /** 내가 인증한 대회(참여 중인 챌린지)의 카드면 true. 관심 키워드 추천, 전체 최신 카드는 false 다. */
    val personalized: Boolean,
    val certifications: List<CertificationFeedResponse>,
)
