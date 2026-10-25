package com.mooncademy.application.util

import com.fasterxml.jackson.annotation.JsonIgnore
import com.mooncademy.application.config.logger.util.ExceptionDistiller
import com.mooncademy.application.config.response.common.enums.ErrorCode
import org.springframework.core.io.Resource
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import java.nio.file.Files
import java.nio.file.Paths

/**
 * 공통 응답 봉투.
 *  - status      : "success" | "failed" | "error"
 *  - statusFlag  : 성공 여부 boolean (프론트 분기용)
 *  - message     : 사용자에게 보여줄 문구
 *  - error       : 실패 시 코드/문구/필드별 문구
 *  - data        : 페이로드
 *  - cause/stackTrace : 응답 JSON 에는 내려가지 않고(@JsonIgnore) ApiLoggingAspect 의 오류 로그에만 쓰인다.
 */
data class ApiResponse<T>(
    val status: String,
    val message: String? = null,
    val error: ApiError? = null,
    val data: T? = null,
    val statusFlag: Boolean,

    @JsonIgnore
    val cause: String? = null,
    @JsonIgnore
    val stackTrace: String? = null,
)

data class ApiError(
    val errorCode: ErrorCode,
    val errorMessage: String,
    val errorMessages: Map<String, String>? = null,
)

object ApiResponseUtil {
    private fun throwableToCause(ex: Throwable?): String? = ex?.let { ExceptionDistiller.getAllCauses(it) }
    private fun throwableToStackTrace(ex: Throwable?): String? = ex?.let { ExceptionDistiller.getAllStackTraces(it) }

    fun successFile(file: Resource): ResponseEntity<Resource> {
        val contentType = Files.probeContentType(Paths.get(file.uri)) ?: MediaType.APPLICATION_OCTET_STREAM_VALUE
        return ResponseEntity
            .ok()
            .contentType(MediaType.parseMediaType(contentType))
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.filename + "\"")
            .body(file)
    }

    fun <T> success(
        message: String,
        data: T? = null,
    ): ResponseEntity<ApiResponse<T>> =
        ResponseEntity.ok(ApiResponse(status = "success", message = message, data = data, statusFlag = true))

    fun <T> createSuccess(
        data: T?,
        message: String,
    ): ResponseEntity<ApiResponse<T>> =
        ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse(status = "success", message = message, data = data, statusFlag = true))

    fun <T> readSuccess(
        data: T?,
        message: String,
    ): ResponseEntity<ApiResponse<T>> =
        ResponseEntity.ok(ApiResponse(status = "success", message = message, data = data, statusFlag = true))

    fun <T> updateSuccess(
        data: T?,
        message: String,
    ): ResponseEntity<ApiResponse<T>> =
        ResponseEntity.ok(ApiResponse(status = "success", message = message, data = data, statusFlag = true))

    // 204 는 본문이 비어 내려가므로 message 가 필요하면 updateSuccess 를 써서 200 으로 내려준다.
    fun deleteSuccess(message: String): ResponseEntity<ApiResponse<Nothing>> =
        ResponseEntity.status(HttpStatus.NO_CONTENT)
            .body(ApiResponse<Nothing>(status = "success", message = message, statusFlag = true))

    fun <T> fail(
        message: String,
        data: T? = null,
        ex: Throwable? = null,
    ): ResponseEntity<ApiResponse<T>> =
        ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            ApiResponse(
                status = "failed",
                message = message,
                data = data,
                statusFlag = false,
                cause = throwableToCause(ex),
                stackTrace = throwableToStackTrace(ex),
            ),
        )

    // GlobalExceptionHandler 용 (400)
    fun <T> fail(
        message: String,
        data: T? = null,
        errorCode: ErrorCode,
        errorMessages: Map<String, String>? = null,
        ex: Throwable? = null,
    ): ResponseEntity<ApiResponse<T>> = fail(message, data, errorCode, errorMessages, ex, HttpStatus.BAD_REQUEST)

    // GlobalExceptionHandler 용 - 400 이 아닌 HTTP 상태를 명시해야 하는 경우 (404, 409, 429 등)
    fun <T> fail(
        message: String,
        data: T? = null,
        errorCode: ErrorCode,
        errorMessages: Map<String, String>? = null,
        ex: Throwable? = null,
        httpStatus: HttpStatus,
    ): ResponseEntity<ApiResponse<T>> =
        ResponseEntity.status(httpStatus).body(
            ApiResponse(
                status = "failed",
                message = message,
                data = data,
                error = ApiError(errorCode, message, errorMessages),
                statusFlag = false,
                cause = throwableToCause(ex),
                stackTrace = throwableToStackTrace(ex),
            ),
        )

    // 서버 오류(5xx)·권한 오류(403) 등 "failed" 와 구분해야 하는 경우
    fun <T> error(
        status: HttpStatus,
        errorCode: ErrorCode,
        errorMessage: String,
        errorMessages: Map<String, String>? = null,
        ex: Throwable? = null,
    ): ResponseEntity<ApiResponse<T>> =
        ResponseEntity.status(status).body(
            ApiResponse(
                status = "error",
                error = ApiError(errorCode, errorMessage, errorMessages),
                statusFlag = false,
                cause = throwableToCause(ex),
                stackTrace = throwableToStackTrace(ex),
            ),
        )
}
