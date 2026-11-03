package com.mooncademy.application.external.cltoo.dto

// cltoo 공통 응답 봉투. 실패 시 data = null, statusFlag = false (status·message·error 는 쓰지 않아 받지 않는다)
data class CltooResponse<T>(
    val data: T? = null,
    val statusFlag: Boolean = false,
)
