package com.mooncademy.application.module.community.repository

import com.mooncademy.application.module.community.exception.CommunityException
import com.mooncademy.application.module.community.repositoryimpl.CommunityMemberRepositorySupport
import org.springframework.stereotype.Component
import java.time.LocalDateTime

@Component
class CommunityMemberRepository(
    private val communityMemberJpaRepository: CommunityMemberJpaRepository,
    private val communityMemberRepositorySupport: CommunityMemberRepositorySupport,
) {
    /** 없는 커뮤니티면 404, 커뮤니티는 있는데 참여하지 않았으면 403. 쿼리는 항상 한 번이다. */
    fun validateCommunityMember(communityId: Long, memberId: Long) {
        when (communityMemberRepositorySupport.findWhetherMemberJoinedActiveCommunity(communityId, memberId)) {
            null -> throw CommunityException.CommunityNotFoundException()
            false -> throw CommunityException.MemberNotJoinedCommunityException()
            true -> Unit
        }
    }

    fun saveCommunityMemberIgnoringDuplicate(communityId: Long, memberId: Long) {
        communityMemberJpaRepository.insertCommunityMemberIgnoringDuplicate(communityId, memberId, LocalDateTime.now())
    }

    fun deleteCommunityMember(communityId: Long, memberId: Long) {
        communityMemberJpaRepository.deleteCommunityMember(communityId, memberId)
    }
}
