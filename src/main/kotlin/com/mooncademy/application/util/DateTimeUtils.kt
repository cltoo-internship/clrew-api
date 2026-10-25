package com.mooncademy.application.util

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.temporal.ChronoField
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

object DateTimeUtils {
    const val DOT_DATE_PATTERN = "yyyy.MM.dd"
    const val KOREAN_DATE_PATTERN = "yyyy년 MM월 dd일"
    const val HOUR_MINUTE_PATTERN = "HH:mm"
    const val YYMMDD_PATTERN = "yyMMdd"
    const val MMDD_HHMM = "MM/dd HH시 mm분"

    private const val DEFAULT_DATE_PATTERN = "yyyy-MM-dd"
    private const val DEFAULT_DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss"

    val SEOUL_ZONE: ZoneId = ZoneId.of("Asia/Seoul")

    // DateTimeFormatter 는 불변·스레드 안전이므로 패턴별로 캐시한다.
    private val dateFormatters = ConcurrentHashMap<String, DateTimeFormatter>()

    val monthDayKoreanFormatter: DateTimeFormatter = DateTimeFormatterBuilder()
        .appendValue(ChronoField.MONTH_OF_YEAR).appendLiteral("월 ")
        .appendValue(ChronoField.DAY_OF_MONTH).appendLiteral("일")
        .toFormatter(Locale.KOREAN)

    private fun getFormatter(pattern: String): DateTimeFormatter =
        dateFormatters.computeIfAbsent(pattern) { DateTimeFormatter.ofPattern(it) }

    // String to LocalDate
    fun toLocalDate(dateStr: String, pattern: String = DEFAULT_DATE_PATTERN): LocalDate =
        LocalDate.parse(dateStr, getFormatter(pattern))

    fun toLocalDateOrNull(dateStr: String?, pattern: String = DEFAULT_DATE_PATTERN): LocalDate? =
        try {
            dateStr?.let { LocalDate.parse(it, getFormatter(pattern)) }
        } catch (e: Exception) {
            null
        }

    // String to LocalDateTime
    fun toLocalDateTime(dateTimeStr: String, pattern: String = DEFAULT_DATE_TIME_PATTERN): LocalDateTime =
        LocalDateTime.parse(dateTimeStr, getFormatter(pattern))

    fun toLocalDateTimeOrNull(dateTimeStr: String?, pattern: String = DEFAULT_DATE_TIME_PATTERN): LocalDateTime? =
        try {
            dateTimeStr?.let { LocalDateTime.parse(it, getFormatter(pattern)) }
        } catch (e: Exception) {
            null
        }

    fun toZonedDateTime(dateTimeStr: String): ZonedDateTime = ZonedDateTime.parse(dateTimeStr)

    fun toLocalTime(timeStr: String): LocalTime = LocalTime.parse(timeStr)

    // LocalDate to String
    fun toString(date: LocalDate, pattern: String = DEFAULT_DATE_PATTERN): String = date.format(getFormatter(pattern))

    fun toStringOrNull(date: LocalDate?, pattern: String = DEFAULT_DATE_PATTERN): String? = date?.format(getFormatter(pattern))

    // LocalDateTime to String
    fun toString(dateTime: LocalDateTime, pattern: String = DEFAULT_DATE_TIME_PATTERN): String =
        dateTime.format(getFormatter(pattern))

    fun toStringOrNull(dateTime: LocalDateTime?, pattern: String = DEFAULT_DATE_TIME_PATTERN): String? =
        dateTime?.format(getFormatter(pattern))

    fun toString(zonedDateTime: ZonedDateTime, pattern: String = DEFAULT_DATE_TIME_PATTERN): String =
        zonedDateTime.format(getFormatter(pattern))

    // 자주 사용되는 패턴들을 위한 편의 메서드
    fun toDateOnlyString(dateTime: LocalDateTime): String = toString(dateTime, DEFAULT_DATE_PATTERN)

    fun toTimeOnlyString(dateTime: LocalDateTime): String = toString(dateTime, "HH:mm:ss")

    fun toISOString(dateTime: LocalDateTime): String = dateTime.toString() // ISO-8601 형식

    fun convertDayOfWeekTypeToKorean(dayWeekType: DayOfWeek): String =
        when (dayWeekType) {
            DayOfWeek.MONDAY -> "월"
            DayOfWeek.TUESDAY -> "화"
            DayOfWeek.WEDNESDAY -> "수"
            DayOfWeek.THURSDAY -> "목"
            DayOfWeek.FRIDAY -> "금"
            DayOfWeek.SATURDAY -> "토"
            DayOfWeek.SUNDAY -> "일"
        }

    // startDate(포함) ~ endDate(미포함) 사이 날짜 수
    fun getDaysBetweenTwoDates(startDate: LocalDate, endDate: LocalDate): Long = startDate.datesUntil(endDate).count()

    fun getDayArrayBetweenTwoDates(startDate: LocalDate, endDate: LocalDate): List<LocalDate> =
        startDate.datesUntil(endDate).toList().sorted()

    // "yyyy-MM-ddTHH:mm:ss+09:00" 처럼 오프셋이 붙은 문자열과 "yyyy-MM-dd HH:mm:ss" 를 모두 받아 pattern 으로 다시 포맷
    fun convertLocalDateTimeStringToPatternString(dateStr: String?, pattern: String): String {
        return dateStr?.let { str ->
            val dateTime = if (str.length > 19) {
                toZonedDateTime(str).toLocalDateTime()
            } else {
                toLocalDateTime(str, pattern)
            }
            toString(dateTime, pattern)
        } ?: ""
    }

    fun convertStringToZonedDateTime(str: String): ZonedDateTime =
        ZonedDateTime.parse(str, DateTimeFormatter.ISO_ZONED_DATE_TIME)

    fun convertZonedDateTimeToDateStr(zonedDateTime: ZonedDateTime?): String =
        zonedDateTime?.format(getFormatter(DEFAULT_DATE_PATTERN)) ?: ""

    fun convertZonedDateTimeToTimeStr(zonedDateTime: ZonedDateTime?): String =
        zonedDateTime?.format(getFormatter(HOUR_MINUTE_PATTERN)) ?: ""

    fun convertZonedDateTimeToDayStrKo(zonedDateTime: ZonedDateTime?): String =
        zonedDateTime?.let { convertDayOfWeekTypeToKorean(it.dayOfWeek) } ?: ""

    // 분 단위 Int → "1시간 30분"
    fun convertIntToKoreanStr(time: Int): String =
        (time / 60).let { if (it > 0) "${it}시간 " else "" } + "${(time % 60)}분"

    fun convertInstantToString(instant: Instant): String =
        getFormatter(DOT_DATE_PATTERN).withZone(SEOUL_ZONE).format(instant)

    // "2025.01.27(월) 14:30"
    fun convertInstantToDateTimeString(instant: Instant): String =
        DateTimeFormatter.ofPattern("yyyy.MM.dd(EEE) HH:mm")
            .withZone(SEOUL_ZONE)
            .withLocale(Locale.KOREAN)
            .format(instant)
}
