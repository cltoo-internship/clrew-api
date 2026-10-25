package com.mooncademy.application.config.logger.util

import kotlin.math.min

/**
 * 예외를 로그에 남길 때 원인 체인·스택을 읽을 만한 길이로 줄인다 (원인 체인 최대 3단계, 프레임 12개).
 * 커스텀 예외로 래핑할 때 원본 예외를 cause 로 넘겨야 여기서 원인이 함께 남는다.
 */
object ExceptionDistiller {

    fun getAllCausesWithStartMessage(e: Throwable?, causes: String): String {
        if (e?.cause == null) return causes
        val updatedCauses = causes + "${e.cause} / "
        return getAllCausesWithStartMessage(e.cause, updatedCauses)
    }

    fun getAllCauses(e: Throwable): String =
        try {
            getAllCausesWithStartMessage(e, "")
        } catch (ex: Exception) {
            "<cause-distill-error: ${ex.message ?: ex.javaClass.name}>"
        }

    fun getAllStackTraces(e: Throwable): String = getEssentialStackTrace(e)

    fun getEssentialStackTrace(e: Throwable): String =
        try {
            buildEssentialStackTrace(e)
        } catch (ex: Exception) {
            "${e.javaClass.name}: ${e.message ?: ""}\n<stack-trace-distill-error: ${ex.message ?: ex.javaClass.name}>"
        }

    private fun buildEssentialStackTrace(e: Throwable): String {
        val sb = StringBuilder()
        var current: Throwable? = e
        var depth = 0

        while (current != null && depth < MAX_CAUSE_DEPTH) {
            if (depth > 0) {
                sb.append("\nCaused by: ")
            }

            sb.append(current.javaClass.name)
            current.message?.takeIf { it.isNotBlank() }?.let { message ->
                sb.append(": ")
                sb.append(message)
            }
            sb.append('\n')

            val stackTraces = current.stackTrace
            val frameCount = min(MAX_STACK_FRAMES_PER_CAUSE, stackTraces.size)
            for (i in 0 until frameCount) {
                sb.append("\tat ")
                sb.append(stackTraces[i])
                sb.append('\n')
            }

            if (stackTraces.size > frameCount) {
                sb.append("\t... ")
                sb.append(stackTraces.size - frameCount)
                sb.append(" more")
                sb.append('\n')
            }

            current = current.cause?.takeIf { it !== current }
            depth += 1
        }

        if (current != null) {
            sb.append("\n... cause chain truncated")
        }

        return sb.toString().trimEnd()
    }

    fun getFirstTwoStackTraces(e: Throwable): String {
        val stackTraces = e.stackTrace
        val sb = StringBuilder()
        val count = min(2, stackTraces.size)
        for (i in 0 until count) {
            sb.append(stackTraces[i].toString())
            sb.append("\n")
        }
        return sb.toString()
    }

    private const val MAX_CAUSE_DEPTH = 3
    private const val MAX_STACK_FRAMES_PER_CAUSE = 12
}
