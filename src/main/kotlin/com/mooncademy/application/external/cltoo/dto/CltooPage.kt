package com.mooncademy.application.external.cltoo.dto

// cltoo 페이지 응답 (page 는 0부터)
data class CltooPage<T>(
    val content: List<T> = emptyList(),
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int,
)
