package com.mooncademy.application.module.member.service

import com.mooncademy.application.module.member.dto.MemberProfileResponse
import com.mooncademy.application.module.member.dto.MyProfileResponse
import com.mooncademy.application.module.member.exception.MemberException
import com.mooncademy.application.module.member.repository.MemberRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class MemberService(
    private val memberRepository: MemberRepository,
) {
    @Transactional(readOnly = true)
    fun getMyProfile(memberId: Long): MyProfileResponse =
        memberRepository.findMyProfileByMemberId(memberId) ?: throw MemberException.MemberNotFoundException()

    @Transactional(readOnly = true)
    fun getMemberProfile(memberId: Long): MemberProfileResponse =
        memberRepository.findMemberProfileByMemberId(memberId) ?: throw MemberException.MemberNotFoundException()
}
