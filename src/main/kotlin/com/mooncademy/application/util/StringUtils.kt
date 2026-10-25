package com.mooncademy.application.util

import java.math.BigDecimal
import java.math.BigInteger
import java.security.MessageDigest
import java.text.DecimalFormat

object StringUtils {
    fun convertStringToBigDecimal(value: String?): BigDecimal =
        try {
            value?.toBigDecimal() ?: BigDecimal.ZERO
        } catch (e: Exception) {
            BigDecimal.ZERO
        }

    fun convertStringToInt(value: String?): Int =
        try {
            value?.toInt() ?: 0
        } catch (e: Exception) {
            0
        }

    fun saferSubstring(startIndex: Int, endIndex: Int, str: String): String =
        if (startIndex >= endIndex || endIndex > str.length) str
        else str.substring(startIndex, endIndex)

    fun saferSubstring(startIndex: Int, str: String): String =
        if (startIndex >= str.length) str
        else str.substring(startIndex)

    fun convertSpecialTagLetterToDom(str: String): String =
        str.replace("&lt;", "<").replace("&gt;", ">")

    // 1234567.5 → "1,234,567.5", 1000.00 → "1,000"
    fun convertBigDecimalToStringWithComma(bigDecimal: BigDecimal): String =
        if (bigDecimal.compareTo(BigDecimal.ZERO) == 0) "0"
        else DecimalFormat("#,##0.00").format(bigDecimal).let {
            if (it.endsWith(".00")) it.dropLast(3)
            else if (it.endsWith(".0")) it.dropLast(2)
            else it
        }

    fun convertBigDecimalToString(bigDecimal: BigDecimal): String =
        try {
            bigDecimal.toString().let {
                if (it.endsWith(".0")) it.dropLast(2) else it
            }
        } catch (_: Exception) { "" }

    fun convertStringToBoolean(str: String): Boolean =
        try { str.toBoolean() } catch (_: Exception) { false }

    // 문자열의 SHA-256 → base62 앞 12자리. 같은 입력이면 같은 코드 (캐시 키, 중복 검사용)
    fun hashCodeGenerator(jsonStr: String): String {
        val length = 12
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(jsonStr.toByteArray(Charsets.UTF_8))

        val alphabet = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz"
        var bi = BigInteger(1, digest)
        val sb = StringBuilder()
        while (bi > BigInteger.ZERO) {
            val (quotient, remainder) = bi.divideAndRemainder(BigInteger.valueOf(62))
            sb.append(alphabet[remainder.toInt()])
            bi = quotient
        }

        val base62 = sb.reverse().toString()
        return if (base62.length >= length) base62.substring(0, length) else base62
    }
}
