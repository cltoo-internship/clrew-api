package com.mooncademy.application.module.challenge.dto

// 인증 하나의 응원 회원 수와 최초 응원자. "{닉네임} 님 외 n명이 응원했어요" 표시에 쓴다
data class CertificationReactors(
    val firstReactorMemberId: Long,
    val reactorCount: Long,
)
