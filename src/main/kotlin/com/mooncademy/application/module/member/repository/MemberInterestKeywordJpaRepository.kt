package com.mooncademy.application.module.member.repository

import com.mooncademy.application.module.member.entity.MemberInterestKeyword
import com.mooncademy.application.module.member.enums.RunningKeyword
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDateTime

interface MemberInterestKeywordJpaRepository : JpaRepository<MemberInterestKeyword, Long> {
    @Query("select mik.keyword from MemberInterestKeyword mik where mik.memberId = :memberId")
    fun findKeywordsByMemberId(@Param("memberId") memberId: Long): List<RunningKeyword>

    @Modifying(flushAutomatically = true)
    @Query(
        nativeQuery = true,
        value = """
            INSERT INTO member_interest_keyword (member_id, keyword, created_at, updated_at)
            VALUES (:memberId, :keyword, :createdAt, :createdAt)
            ON CONFLICT (member_id, keyword) DO NOTHING
        """,
    )
    fun insertMemberInterestKeywordIgnoringDuplicate(
        @Param("memberId") memberId: Long,
        @Param("keyword") keyword: String,
        @Param("createdAt") createdAt: LocalDateTime,
    ): Int

    @Modifying
    @Query("delete from MemberInterestKeyword mik where mik.memberId = :memberId and mik.keyword in :keywords")
    fun deleteInterestKeywordsOfMember(
        @Param("memberId") memberId: Long,
        @Param("keywords") keywords: Collection<RunningKeyword>,
    ): Int
}
