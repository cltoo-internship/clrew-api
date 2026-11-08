package com.mooncademy.application.module.challenge.dto

// 오늘 이 대회에 인증한 회원. 이벤트 상세 · 커뮤니티 탭의 겹친 프로필에 쓴다. 탈퇴한 회원은 memberName 이 null 이다
data class TodayCertifiedMemberResponse(
    val memberId: Long,
    val memberName: String?,
)
