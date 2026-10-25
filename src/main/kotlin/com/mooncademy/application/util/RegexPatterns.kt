package com.mooncademy.application.util

object RegexPatterns {
    const val EMAIL_VALID = "^[\\w-_.+]*[\\w-_.]@([\\w]+\\.)+[\\w]+[\\w]\$"
    const val PHONE_NUMBER_KR = "^01[016789]-?\\d{3,4}-?\\d{4}\$"
}
