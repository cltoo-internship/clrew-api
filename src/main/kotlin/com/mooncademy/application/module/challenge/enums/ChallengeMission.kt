package com.mooncademy.application.module.challenge.enums

enum class ChallengeMission(
    val weekNumber: Int,
    val title: String,
    val description: String,
    val requiredCount: Int,
) {
    WEEK_1(1, "나의 러닝 목표 설정하기", "완주, 기록 단축처럼 이번 대회에서 이루고 싶은 목표를 정하고 편한 속도로 몸을 풀어요", 3),
    WEEK_2(2, "나만의 페이스 찾아보기", "대화할 수 있을 만큼 편한 속도로 달리며 내 페이스를 확인해요", 3),
    WEEK_3(3, "새로운 러닝 코스 달려보기", "늘 달리던 길 대신 새 코스를 달리며 다양한 길에 적응해요", 3),
    WEEK_4(4, "지난 러닝 기록과 비교해 보기", "1~3주차 인증 기록과 비교해 거리와 페이스가 어떻게 달라졌는지 확인해요", 3),
    WEEK_5(5, "평소보다 긴 거리 도전하기", "한 번은 평소보다 조금 더 길게 달려 대회 거리에 자신감을 붙여요", 3),
    WEEK_6(6, "대회 당일 장비로 달려보기", "대회 날 신을 신발과 옷으로 달려보며 불편한 점을 미리 찾아요", 3),
    WEEK_7(7, "컨디션 조절하며 달리기", "거리와 강도를 줄여 가볍게 달리고 충분히 쉬어요", 3),
    WEEK_8(8, "가벼운 스트레칭으로 몸 풀기", "드디어 대회 주간이에요! 무리한 훈련보다는 가벼운 스트레칭으로 몸을 풀고 컨디션을 조절해 보세요.", 1),
    ;

    companion object {
        fun ofWeekNumber(weekNumber: Int): ChallengeMission = entries.first { it.weekNumber == weekNumber }
    }
}
