package com.mooncademy.application.util

import org.springframework.stereotype.Component

/**
 * 클라이언트에 내려주는 개인정보 마스킹.
 */
@Component
class MaskingUtil {

    // 아이디 길이의 3분의 1 을 뒷글자부터 마스킹: abcdef@x.com → abcd**@x.com
    fun maskEmail(email: String): String {
        val regex = Regex(RegexPatterns.EMAIL_VALID)
        val match = regex.find(email) ?: return email
        val id = match.value.substringBefore("@")
        val maskCount = id.length / 3
        val maskedId = if (maskCount > 0) {
            id.substring(0, id.length - maskCount) + "*".repeat(maskCount)
        } else {
            id.substring(0, id.length - 1) + "*".repeat(1)
        }
        return "$maskedId@${match.value.substringAfter("@")}"
    }

    // 010-1234-5678 → 010-xxxx-5678
    fun maskPhoneNumber(phoneNumber: String): String {
        return phoneNumber.split("-").let { parts ->
            if (parts.size == 3) {
                "${parts[0]}-xxxx-${parts[2]}"
            } else {
                phoneNumber
            }
        }
    }
}
