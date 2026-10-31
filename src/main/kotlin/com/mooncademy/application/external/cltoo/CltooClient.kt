package com.mooncademy.application.external.cltoo

import com.mooncademy.application.external.cltoo.dto.CltooPage
import com.mooncademy.application.external.cltoo.dto.CltooProduct
import com.mooncademy.application.external.cltoo.dto.CltooProductSearchQuery
import com.mooncademy.application.external.cltoo.dto.CltooResponse
import com.mooncademy.application.external.common.ExternalApiClientFactory
import com.mooncademy.application.external.common.ExternalApiException
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.service.annotation.GetExchange
import org.springframework.web.service.annotation.HttpExchange

@Component
class CltooClient(
    externalApiClientFactory: ExternalApiClientFactory,
    @Value("\${app.external.cltoo.base-url}") baseUrl: String,
) {
    private val cltooApi = externalApiClientFactory.createClient<CltooApi>(baseUrl)

    fun getProducts(query: CltooProductSearchQuery): CltooPage<CltooProduct> =
        unwrap(ExternalApiException.translateFailures { cltooApi.getProducts(query.toQueryParams()) })

    private fun <T> unwrap(response: CltooResponse<T>): T {
        if (!response.statusFlag) throw ExternalApiException.ExternalApiErrorResponseException()
        return response.data ?: throw ExternalApiException.ExternalApiInvalidResponseException()
    }

    @HttpExchange(accept = [MediaType.APPLICATION_JSON_VALUE])
    private interface CltooApi {
        @GetExchange("/products")
        fun getProducts(@RequestParam queryParams: Map<String, String>): CltooResponse<CltooPage<CltooProduct>>
    }
}
