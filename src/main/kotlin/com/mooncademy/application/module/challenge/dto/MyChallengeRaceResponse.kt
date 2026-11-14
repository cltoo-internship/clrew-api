package com.mooncademy.application.module.challenge.dto

import java.time.LocalDateTime

data class MyChallengeRaceResponse(
    val raceId: Long,
    val name: String,
    val startAt: LocalDateTime,
    val currentWeekNumber: Int?,
    val missionTitle: String?,
    val certifiedTodayByMe: Boolean,
    /** 오늘 내가 이 대회로 올린 인증 id. [오늘 인증 완료] 에서 내 인증카드 상세(M1-2-2)로 보낼 때 쓴다. 오늘 인증하지 않았으면 null */
    val todayCertificationId: Long?,
    /** 이번 주차에 내가 이 대회로 남긴 인증 수. 홈 내 챌린지 카드의 'n/3' 에 쓴다 */
    val myCertificationCountInWeek: Int,
    /** 이번 주차 미션의 달성 기준 인증 수. 진행 중인 주차가 없으면 null */
    val requiredCount: Int?,
    val weekAchievedByMe: Boolean,
    val certifiableToday: Boolean,
)
