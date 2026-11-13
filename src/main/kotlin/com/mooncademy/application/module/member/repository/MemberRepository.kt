package com.mooncademy.application.module.member.repository

import com.mooncademy.application.module.member.dto.MemberCredential
import com.mooncademy.application.module.member.dto.MemberNameInfo
import com.mooncademy.application.module.member.dto.MemberProfileResponse
import com.mooncademy.application.module.member.dto.MyProfileResponse
import com.mooncademy.application.module.member.entity.Member
import com.mooncademy.application.module.member.exception.MemberException
import com.mooncademy.application.module.member.repositoryimpl.MemberRepositorySupport
import com.mooncademy.application.util.violatedConstraintName
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Component

@Component
class MemberRepository(
    private val memberJpaRepository: MemberJpaRepository,
    private val memberRepositorySupport: MemberRepositorySupport,
) {
    fun saveMember(member: Member): Member =
        try {
            memberJpaRepository.saveAndFlush(member)
        } catch (e: DataIntegrityViolationException) {
            throw when (e.violatedConstraintName()) {
                Member.UQ_MEMBER_EMAIL -> MemberException.MemberDuplicateEmailException(cause = e)
                Member.UQ_MEMBER_NAME -> MemberException.MemberDuplicateNameException(cause = e)
                else -> e
            }
        }

    fun existsMemberByEmail(email: String): Boolean = memberJpaRepository.existsByEmail(email)

    fun existsMemberByName(name: String): Boolean = memberJpaRepository.existsByName(name)

    fun findActiveMemberById(memberId: Long): Member? = memberJpaRepository.findByIdAndDeletedAtIsNull(memberId)

    fun findActiveMemberByEmail(email: String): Member? = memberJpaRepository.findByEmailAndDeletedAtIsNull(email)

    fun findMemberCredentialByEmail(email: String): MemberCredential? =
        memberRepositorySupport.findActiveMemberCredentialByEmail(email)

    fun findMyProfileByMemberId(memberId: Long): MyProfileResponse? =
        memberRepositorySupport.findMyProfileByMemberId(memberId)

    fun findMemberProfileByMemberId(memberId: Long): MemberProfileResponse? =
        memberRepositorySupport.findMemberProfileByMemberId(memberId)

    fun findActiveMemberNames(memberIds: List<Long>): List<MemberNameInfo> =
        memberRepositorySupport.findActiveMemberNames(memberIds)
}
