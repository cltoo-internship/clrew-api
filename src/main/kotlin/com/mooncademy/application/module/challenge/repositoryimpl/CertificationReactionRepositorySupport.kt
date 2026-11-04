package com.mooncademy.application.module.challenge.repositoryimpl

import com.mooncademy.application.module.challenge.dto.CertificationReactionCount
import com.mooncademy.application.module.challenge.dto.CertificationReactorSummary
import com.mooncademy.application.module.challenge.dto.QCertificationReactionCount
import com.mooncademy.application.module.challenge.dto.QCertificationReactorSummary
import com.mooncademy.application.module.challenge.entity.QCertificationReaction.certificationReaction
import com.querydsl.jpa.impl.JPAQueryFactory
import org.springframework.stereotype.Component

@Component
class CertificationReactionRepositorySupport(
    private val queryFactory: JPAQueryFactory,
) {
    fun findReactionCounts(certificationIds: List<Long>): List<CertificationReactionCount> =
        queryFactory.select(
            QCertificationReactionCount(
                certificationReaction.certificationId,
                certificationReaction.emoji,
                certificationReaction.count(),
            ),
        )
            .from(certificationReaction)
            .where(certificationReaction.certificationId.`in`(certificationIds))
            .groupBy(certificationReaction.certificationId, certificationReaction.emoji)
            .fetch()

    fun findReactorSummaries(certificationIds: List<Long>): List<CertificationReactorSummary> =
        queryFactory
            .select(
                QCertificationReactorSummary(
                    certificationReaction.certificationId,
                    certificationReaction.memberId.countDistinct(),
                    certificationReaction.id.min(),
                ),
            )
            .from(certificationReaction)
            .where(certificationReaction.certificationId.`in`(certificationIds))
            .groupBy(certificationReaction.certificationId)
            .fetch()
}
