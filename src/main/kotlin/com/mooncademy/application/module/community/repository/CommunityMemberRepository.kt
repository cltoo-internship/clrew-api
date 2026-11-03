package com.mooncademy.application.module.community.repository

import org.springframework.stereotype.Component
import java.time.LocalDateTime

@Component
class CommunityMemberRepository(
    private val communityMemberJpaRepository: CommunityMemberJpaRepository,
) {
    fun saveCommunityMemberIgnoringDuplicate(communityId: Long, memberId: Long) {
        communityMemberJpaRepository.insertCommunityMemberIgnoringDuplicate(communityId, memberId, LocalDateTime.now())
    }

    fun deleteCommunityMember(communityId: Long, memberId: Long) {
        communityMemberJpaRepository.deleteCommunityMember(communityId, memberId)
    }
}
