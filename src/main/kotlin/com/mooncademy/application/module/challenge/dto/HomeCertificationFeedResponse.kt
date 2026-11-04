package com.mooncademy.application.module.challenge.dto

data class HomeCertificationFeedResponse(
    val personalized: Boolean,
    val certifications: List<CertificationFeedResponse>,
)
