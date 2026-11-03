package com.mooncademy.application.module.challenge.repository

import com.mooncademy.application.module.challenge.entity.Certification
import org.springframework.stereotype.Component

@Component
class CertificationRepository(
    private val certificationJpaRepository: CertificationJpaRepository,
) {
    fun findCertifications(ids: List<Long>): List<Certification> = certificationJpaRepository.findAllById(ids)

    fun saveCertification(certification: Certification): Certification =
        certificationJpaRepository.save(certification)

    fun findMyCertification(memberId: Long, certificationId: Long): Certification? =
        certificationJpaRepository.findByIdAndMemberId(certificationId, memberId)

    fun existsCertification(id: Long): Boolean =
        certificationJpaRepository.existsById(id)
}
