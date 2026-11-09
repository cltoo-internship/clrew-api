package com.mooncademy.application.module.community.repository

import com.mooncademy.application.module.community.dto.CommunityResponse
import com.mooncademy.application.module.community.entity.Community
import com.mooncademy.application.module.community.exception.CommunityException
import com.mooncademy.application.module.community.repositoryimpl.CommunityRepositorySupport
import com.mooncademy.application.util.violatedConstraintName
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Component
import java.time.LocalDateTime

@Component
class CommunityRepository(
    private val communityJpaRepository: CommunityJpaRepository,
    private val communityRepositorySupport: CommunityRepositorySupport,
) {
    fun saveCommunity(community: Community): Community =
        try {
            communityJpaRepository.saveAndFlush(community)
        } catch (e: DataIntegrityViolationException) {
            throw when (e.violatedConstraintName()) {
                Community.UQ_COMMUNITY_RACE_ID -> CommunityException.CommunityDuplicatedRaceException(cause = e)
                else -> e
            }
        }

    fun validateActiveCommunity(communityId: Long) {
        if (!communityJpaRepository.existsByIdAndDeletedAtIsNull(communityId)) {
            throw CommunityException.CommunityNotFoundException()
        }
    }

    fun findActiveCommunityByRaceId(raceId: Long): CommunityResponse? =
        communityRepositorySupport.findActiveCommunityByRaceId(raceId)

    fun findActiveRaceStartAtByCommunityId(communityId: Long): LocalDateTime =
        communityRepositorySupport.findActiveRaceStartAtByCommunityId(communityId)
            ?: throw CommunityException.CommunityNotFoundException()

    fun findActiveCommunitiesByRaceIds(raceIds: List<Long>): List<Community> =
        communityJpaRepository.findAllByRaceIdInAndDeletedAtIsNull(raceIds)
}
