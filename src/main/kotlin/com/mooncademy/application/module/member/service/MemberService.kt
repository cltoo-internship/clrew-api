package com.mooncademy.application.module.member.service

import com.mooncademy.application.module.member.dto.MemberNameAvailabilityResponse
import com.mooncademy.application.module.member.dto.MemberProfileResponse
import com.mooncademy.application.module.member.dto.MyProfileResponse
import com.mooncademy.application.module.member.dto.OnboardingRequest
import com.mooncademy.application.module.member.exception.MemberException
import com.mooncademy.application.module.member.repository.MemberInterestKeywordRepository
import com.mooncademy.application.module.member.repository.MemberRepository
import com.mooncademy.application.module.race.bo.RaceBookmarkBo
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class MemberService(
    private val memberRepository: MemberRepository,
    private val memberInterestKeywordRepository: MemberInterestKeywordRepository,
    private val raceBookmarkBo: RaceBookmarkBo,
) {
    @Transactional(readOnly = true)
    fun getMyProfile(memberId: Long): MyProfileResponse =
        memberRepository.findMyProfileByMemberId(memberId) ?: throw MemberException.MemberNotFoundException()

    @Transactional(readOnly = true)
    fun getMemberProfile(memberId: Long): MemberProfileResponse =
        memberRepository.findMemberProfileByMemberId(memberId) ?: throw MemberException.MemberNotFoundException()

    @Transactional(readOnly = true)
    fun checkNameAvailability(name: String): MemberNameAvailabilityResponse =
        MemberNameAvailabilityResponse(available = !memberRepository.existsMemberByName(name.trim()))

    @Transactional
    fun saveOnboarding(memberId: Long, request: OnboardingRequest) {
        val member = memberRepository.findActiveMemberById(memberId) ?: throw MemberException.MemberNotFoundException()
        member.runningPace = request.runningPace

        val keywords = request.interestKeywords.toSet()
        val existingKeywords = memberInterestKeywordRepository.findKeywordsByMemberId(memberId).toSet()
        memberInterestKeywordRepository.deleteInterestKeywordsOfMember(memberId, existingKeywords - keywords)
        (keywords - existingKeywords).forEach {
            memberInterestKeywordRepository.saveMemberInterestKeywordIgnoringDuplicate(memberId, it)
        }

        raceBookmarkBo.bookmarkRacesForMember(memberId, request.bookmarkedRaceIds.toSet())
    }
}
