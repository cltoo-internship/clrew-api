package com.mooncademy.application.module.challenge.repository

import com.mooncademy.application.module.challenge.dto.CertificationReactionCount
import com.mooncademy.application.module.challenge.dto.CertificationReactorSummary
import com.mooncademy.application.module.challenge.entity.CertificationReaction
import com.mooncademy.application.module.challenge.enums.CheerEmoji
import com.mooncademy.application.module.challenge.repositoryimpl.CertificationReactionRepositorySupport
import org.springframework.stereotype.Component
import java.time.LocalDateTime

@Component
class CertificationReactionRepository(
    private val certificationReactionJpaRepository: CertificationReactionJpaRepository,
    private val certificationReactionRepositorySupport: CertificationReactionRepositorySupport,
) {
    fun findMyReactions(memberId: Long, certificationIds: List<Long>): List<CertificationReaction> =
        certificationReactionJpaRepository.findAllByMemberIdAndCertificationIdIn(memberId, certificationIds)

    fun findReactionCounts(certificationIds: List<Long>): List<CertificationReactionCount> =
        certificationReactionRepositorySupport.findReactionCounts(certificationIds)

    fun findReactorSummaries(certificationIds: List<Long>): List<CertificationReactorSummary> =
        certificationReactionRepositorySupport.findReactorSummaries(certificationIds)

    fun findReactions(ids: List<Long>): List<CertificationReaction> =
        certificationReactionJpaRepository.findAllById(ids)

    fun saveReactionIgnoringDuplicate(certificationId: Long, memberId: Long, emoji: CheerEmoji) {
        certificationReactionJpaRepository.insertReactionIgnoringDuplicate(
            certificationId,
            memberId,
            emoji.name,
            LocalDateTime.now(),
        )
    }

    fun deleteReaction(certificationId: Long, memberId: Long, emoji: CheerEmoji) {
        certificationReactionJpaRepository.deleteReaction(certificationId, memberId, emoji)
    }
}
