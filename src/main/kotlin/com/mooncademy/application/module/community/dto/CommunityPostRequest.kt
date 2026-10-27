package com.mooncademy.application.module.community.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size

data class CommunityPostRequest(
    @field:Positive(message = "말머리가 올바르지 않습니다.")
    val communityPostCategoryId: Long? = null,

    @field:NotBlank(message = "제목을 입력해주세요.")
    @field:Size(max = 100, message = "제목은 100자 이하로 입력해주세요.")
    val title: String,

    @field:NotBlank(message = "내용을 입력해주세요.")
    @field:Size(max = 5000, message = "내용은 5000자 이하로 입력해주세요.")
    val content: String,
)
