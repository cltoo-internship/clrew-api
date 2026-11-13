package com.mooncademy.application.module.member.repository

import com.mooncademy.application.module.member.entity.Member
import org.springframework.data.jpa.repository.JpaRepository

interface MemberJpaRepository : JpaRepository<Member, Long> {
    fun existsByEmail(email: String): Boolean

    fun existsByName(name: String): Boolean

    fun findByIdAndDeletedAtIsNull(id: Long): Member?

    fun findByEmailAndDeletedAtIsNull(email: String): Member?
}
