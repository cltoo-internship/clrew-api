package com.mooncademy.application.module.challenge.service

import com.mooncademy.application.module.challenge.enums.CheerEmoji
import com.mooncademy.application.module.challenge.exception.ChallengeException
import com.mooncademy.application.module.challenge.repository.CertificationReactionRepository
import com.mooncademy.application.module.challenge.repository.CertificationRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CertificationReactionService(
    private val certificationRepository: CertificationRepository,
    private val certificationReactionRepository: CertificationReactionRepository,
) {
    /**
     * 이미 누른 이모지면 아무 일도 하지 않는다.
     * 동시 요청 예: 1번 트랜잭션이 같은 (certification_id, member_id, emoji) 를 insert 하고 커밋 →
     * 2번 트랜잭션의 insert 는 ON CONFLICT DO NOTHING 으로 0행 처리되어 오류가 나지 않는다.
     */
    @Transactional
    fun createReaction(memberId: Long, certificationId: Long, emoji: CheerEmoji) {
        if (!certificationRepository.existsCertification(certificationId)) {
            throw ChallengeException.CertificationNotFoundException()
        }

        certificationReactionRepository.saveReactionIgnoringDuplicate(certificationId, memberId, emoji)
    }

    /** 이미 취소한 이모지면 아무 일도 하지 않는다. */
    @Transactional
    fun deleteReaction(memberId: Long, certificationId: Long, emoji: CheerEmoji) {
        certificationReactionRepository.deleteReaction(certificationId, memberId, emoji)
    }
}
