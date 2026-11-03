package com.mooncademy.application.module.challenge.repository

import com.mooncademy.application.module.challenge.entity.Certification
import org.springframework.data.jpa.repository.JpaRepository

interface CertificationJpaRepository : JpaRepository<Certification, Long> {
    fun findByIdAndMemberId(id: Long, memberId: Long): Certification?
}
