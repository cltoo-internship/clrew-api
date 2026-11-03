package com.mooncademy.application.module.member.repository

import com.mooncademy.application.module.member.enums.RunningKeyword
import org.springframework.stereotype.Component
import java.time.LocalDateTime

@Component
class MemberInterestKeywordRepository(
    private val memberInterestKeywordJpaRepository: MemberInterestKeywordJpaRepository,
) {
    fun findKeywordsByMemberId(memberId: Long): List<RunningKeyword> =
        memberInterestKeywordJpaRepository.findKeywordsByMemberId(memberId)

    fun saveMemberInterestKeywordIgnoringDuplicate(memberId: Long, keyword: RunningKeyword) {
        memberInterestKeywordJpaRepository.insertMemberInterestKeywordIgnoringDuplicate(
            memberId,
            keyword.name,
            LocalDateTime.now(),
        )
    }

    fun deleteInterestKeywordsOfMember(memberId: Long, keywords: Collection<RunningKeyword>) {
        if (keywords.isEmpty()) return
        memberInterestKeywordJpaRepository.deleteInterestKeywordsOfMember(memberId, keywords)
    }
}
