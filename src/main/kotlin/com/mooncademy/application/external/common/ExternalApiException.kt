package com.mooncademy.application.external.common

import com.mooncademy.application.config.response.common.enums.ErrorCode
import com.mooncademy.application.config.response.error.exception.AppException
import org.springframework.http.HttpStatus
import org.springframework.web.client.ResourceAccessException
import org.springframework.web.client.RestClientException
import org.springframework.web.client.RestClientResponseException

sealed class ExternalApiException(
    statusCode: HttpStatus,
    message: String,
    cause: Throwable? = null,
) : AppException(statusCode, message, cause, ErrorCode.E000) {

    class ExternalApiUnavailableException(
        cause: Throwable? = null,
    ) : ExternalApiException(HttpStatus.SERVICE_UNAVAILABLE, "외부 서비스에 연결할 수 없습니다.", cause)

    class ExternalApiErrorResponseException(
        cause: Throwable? = null,
    ) : ExternalApiException(HttpStatus.BAD_GATEWAY, "외부 서비스가 오류를 응답했습니다.", cause)

    class ExternalApiInvalidResponseException(
        cause: Throwable? = null,
    ) : ExternalApiException(HttpStatus.BAD_GATEWAY, "외부 서비스의 응답을 해석할 수 없습니다.", cause)

    companion object {
        fun <T> translateFailures(call: () -> T): T =
            try {
                call()
            } catch (e: RestClientResponseException) {
                throw ExternalApiErrorResponseException(e)
            } catch (e: ResourceAccessException) {
                throw ExternalApiUnavailableException(e)
            } catch (e: RestClientException) {
                throw ExternalApiInvalidResponseException(e)
            }
    }
}
