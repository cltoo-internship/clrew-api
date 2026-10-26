package com.mooncademy.application.util

import org.hibernate.exception.ConstraintViolationException
import org.springframework.dao.DataIntegrityViolationException

/**
 * 위반된 DB 제약 이름. 메시지 문자열 대신 Hibernate 가 DB 오류 응답에서 뽑아 둔 ConstraintViolationException.constraintName 을 쓴다.
 * 제약 위반이 아니면 null.
 */
fun DataIntegrityViolationException.violatedConstraintName(): String? =
    generateSequence(this as Throwable) { it.cause }
        .filterIsInstance<ConstraintViolationException>()
        .firstOrNull()
        ?.constraintName?.lowercase()
