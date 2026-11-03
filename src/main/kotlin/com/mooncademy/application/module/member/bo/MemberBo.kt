package com.mooncademy.application.module.member.bo

import com.mooncademy.application.module.member.dto.MemberCredential
import com.mooncademy.application.module.member.entity.Member
import com.mooncademy.application.module.member.exception.MemberException
import com.mooncademy.application.module.member.repository.MemberRepository
import org.springframework.stereotype.Component

@Component
class MemberBo(
    private val memberRepository: MemberRepository,
) {
    fun createMember(email: String, encodedPassword: String, name: String, marketingAgreed: Boolean): Long {
        if (memberRepository.existsMemberByEmail(email)) {
            throw MemberException.MemberDuplicateEmailException()
        }

        if (memberRepository.existsMemberByName(name)) {
            throw MemberException.MemberDuplicateNameException()
        }

        val member = memberRepository.saveMember(
            Member(email = email, password = encodedPassword, name = name, marketingAgreed = marketingAgreed),
        )
        return member.id!!
    }

    fun findActiveMemberCredentialByEmail(email: String): MemberCredential? =
        memberRepository.findMemberCredentialByEmail(email)
}
