package com.mooncademy.application.module.common.entity

import jakarta.persistence.Column
import jakarta.persistence.EntityListeners
import jakarta.persistence.MappedSuperclass
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.time.LocalDateTime

/**
 * created_at / updated_at 공통 컬럼. 테이블에 두 컬럼이 있는 엔터티는 이걸 상속한다.
 *
 * id 는 여기 두지 않는다. 각 엔터티가 테이블 그대로 선언한다:
 *   @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "id") var id: Long? = null
 *
 * soft delete 가 필요한 엔터티는 `@Column(name = "deleted_at") var deletedAt: LocalDateTime? = null` 을 직접 둔다
 * (별도 deleted boolean 은 만들지 않는다).
 */
@MappedSuperclass
@EntityListeners(AuditingEntityListener::class)
abstract class BaseTimeEntity {

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    var createdAt: LocalDateTime = LocalDateTime.now()
        protected set

    @LastModifiedDate
    @Column(name = "updated_at")
    var updatedAt: LocalDateTime? = null
        protected set
}
