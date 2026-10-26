package com.mooncademy.application.module.member.repositoryimpl

import com.mooncademy.application.module.member.dto.MemberProfileResponse
import com.mooncademy.application.module.member.dto.MyProfileResponse
import com.mooncademy.application.module.member.dto.QMemberProfileResponse
import com.mooncademy.application.module.member.dto.QMyProfileResponse
import com.mooncademy.application.module.member.entity.QMember.member
import com.querydsl.jpa.impl.JPAQueryFactory
import org.springframework.stereotype.Component

// 두 조회 모두 탈퇴 회원(member.deleted_at IS NOT NULL)은 제외한다.
@Component
class MemberRepositorySupport(
    private val queryFactory: JPAQueryFactory,
) {
    fun findMyProfileByMemberId(memberId: Long): MyProfileResponse? =
        queryFactory
            .select(QMyProfileResponse(member.id, member.email, member.name, member.role, member.createdAt))
            .from(member)
            .where(member.id.eq(memberId), member.deletedAt.isNull)
            .fetchOne()

    fun findMemberProfileByMemberId(memberId: Long): MemberProfileResponse? =
        queryFactory
            .select(QMemberProfileResponse(member.id, member.name, member.createdAt))
            .from(member)
            .where(member.id.eq(memberId), member.deletedAt.isNull)
            .fetchOne()
}
