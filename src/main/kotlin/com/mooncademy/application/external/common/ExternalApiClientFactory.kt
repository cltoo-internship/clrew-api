package com.mooncademy.application.external.common

import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.mooncademy.application.config.response.error.DirectLogger
import org.springframework.boot.web.client.ClientHttpRequestFactories
import org.springframework.boot.web.client.ClientHttpRequestFactorySettings
import org.springframework.http.HttpRequest
import org.springframework.http.ResponseEntity
import org.springframework.http.client.BufferingClientHttpRequestFactory
import org.springframework.http.client.ClientHttpRequestExecution
import org.springframework.http.client.ClientHttpResponse
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.support.RestClientAdapter
import org.springframework.web.service.invoker.HttpServiceProxyFactory
import java.io.IOException
import java.time.Duration
import kotlin.reflect.KClass

/** `@HttpExchange` 인터페이스로 외부 API 클라이언트를 만든다. 모든 업체가 같은 타임아웃·로깅·JSON 설정을 쓴다. */
@Component
class ExternalApiClientFactory(
    private val restClientBuilder: RestClient.Builder,
    objectMapper: ObjectMapper,
) {
    // 외부 API 는 예고 없이 enum 값을 늘릴 수 있으므로 모르는 값은 @JsonEnumDefaultValue 상수로 읽는다 (우리 API 의 ObjectMapper 는 그대로)
    private val externalObjectMapper: ObjectMapper =
        objectMapper.copy().enable(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_USING_DEFAULT_VALUE)

    // 로깅 인터셉터가 응답 본문을 먼저 읽으므로 RestClient 가 다시 읽을 수 있게 버퍼링한다
    private val requestFactory =
        BufferingClientHttpRequestFactory(
            ClientHttpRequestFactories.get(
                ClientHttpRequestFactorySettings.DEFAULTS
                    .withConnectTimeout(Duration.ofSeconds(2))
                    .withReadTimeout(Duration.ofSeconds(10)),
            ),
        )

    final inline fun <reified T : Any> createClient(baseUrl: String): T = createClient(T::class, baseUrl)

    fun <T : Any> createClient(clientType: KClass<T>, baseUrl: String): T {
        val restClient =
            restClientBuilder.clone()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .requestInterceptor(::logExchange)
                .messageConverters { converters ->
                    converters.removeIf { it is MappingJackson2HttpMessageConverter }
                    converters.add(MappingJackson2HttpMessageConverter(externalObjectMapper))
                }
                .build()

        return HttpServiceProxyFactory
            .builderFor(RestClientAdapter.create(restClient))
            .build()
            .createClient(clientType.java)
    }

    private fun logExchange(
        request: HttpRequest,
        body: ByteArray,
        execution: ClientHttpRequestExecution,
    ): ClientHttpResponse {
        val url = request.uri.toString()
        DirectLogger.logRestTemplateBefore(request.method, url, request.headers, body)

        val response =
            try {
                execution.execute(request, body)
            } catch (e: IOException) {
                DirectLogger.logRestTemplateError(request.method, url, request.headers, body, e)
                throw e
            }

        val responseBody = runCatching { response.body.readAllBytes() }.getOrNull()
        DirectLogger.logRestTemplateAfter(ResponseEntity(responseBody, response.headers, response.statusCode))
        return response
    }
}
