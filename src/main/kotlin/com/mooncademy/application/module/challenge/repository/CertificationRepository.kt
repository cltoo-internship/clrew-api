package com.mooncademy.application.module.challenge.repository

import com.mooncademy.application.module.challenge.entity.Certification
import org.springframework.stereotype.Component

@Component
class CertificationRepository(
    private val certificationJpaRepository: CertificationJpaRepository,
) {
    fun saveCertification(certification: Certification): Certification =
        certificationJpaRepository.save(certification)
}
