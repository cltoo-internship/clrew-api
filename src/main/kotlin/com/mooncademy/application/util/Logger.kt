package com.mooncademy.application.util

import org.slf4j.LoggerFactory

// 사용: private val log = logger()  (클래스 안에서) — 단순 CRUD 추적용 info 로그는 ApiLoggingAspect 가 대신하므로 남기지 않는다.
inline fun <reified T> T.logger() = LoggerFactory.getLogger(T::class.java)!!
