package com.mooncademy.application.module.race.dto

// 이 대회 챌린지에 인증한 회원. 이벤트 상세 "N명이 함께 달리는 중!" 옆 겹친 프로필에 쓴다. 탈퇴한 회원은 memberName 이 null 이다
data class RaceCertifiedMemberResponse(
    val memberId: Long,
    val memberName: String?,
)
