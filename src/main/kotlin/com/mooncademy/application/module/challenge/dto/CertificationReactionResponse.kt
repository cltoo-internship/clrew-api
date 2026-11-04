package com.mooncademy.application.module.challenge.dto

import com.mooncademy.application.module.challenge.enums.CheerEmoji

data class CertificationReactionResponse(
    val emoji: CheerEmoji,
    val count: Long,
    val reactedByMe: Boolean,
)
