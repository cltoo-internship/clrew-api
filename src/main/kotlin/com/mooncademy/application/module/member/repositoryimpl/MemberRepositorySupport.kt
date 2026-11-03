package com.mooncademy.application.module.member.repositoryimpl

import com.mooncademy.application.module.member.dto.MemberCredential
import com.mooncademy.application.module.member.dto.MemberNameInfo
import com.mooncademy.application.module.member.dto.MemberProfileResponse
import com.mooncademy.application.module.member.dto.MyProfileResponse
import com.mooncademy.application.module.member.dto.QMemberCredential
import com.mooncademy.application.module.member.dto.QMemberNameInfo
import com.mooncademy.application.module.member.dto.QMemberProfileResponse
import com.mooncademy.application.module.member.dto.QMyProfileResponse
import com.mooncademy.application.module.member.entity.QMember.member
import com.querydsl.jpa.impl.JPAQueryFactory
import org.springframework.stereotype.Component

@Component
class MemberRepositorySupport(
    private val queryFactory: JPAQueryFactory,
) {
    fun findMyProfileByMemberId(memberId: Long): MyProfileResponse? =
        queryFactory
            .select(
                QMyProfileResponse(
                    member.id,
                    member.email,
                    member.name,
                    member.role,
                    member.runningPace,
                    member.createdAt,
                ),
            )
            .from(member)
            .where(member.id.eq(memberId), member.deletedAt.isNull)
            .fetchOne()

    fun findMemberProfileByMemberId(memberId: Long): MemberProfileResponse? =
        queryFactory
            .select(QMemberProfileResponse(member.id, member.name, member.createdAt))
            .from(member)
            .where(member.id.eq(memberId), member.deletedAt.isNull)
            .fetchOne()

    fun findActiveMemberCredentialByEmail(email: String): MemberCredential? =
        queryFactory
            .select(QMemberCredential(member.id, member.role, member.password))
            .from(member)
            .where(member.email.eq(email), member.deletedAt.isNull)
            .fetchOne()

    fun findActiveMemberNames(memberIds: List<Long>): List<MemberNameInfo> =
        queryFactory.select(QMemberNameInfo(member.id, member.name))
            .from(member)
            .where(member.id.`in`(memberIds), member.deletedAt.isNull)
            .fetch()
}
