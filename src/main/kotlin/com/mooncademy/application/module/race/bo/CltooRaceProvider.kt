package com.mooncademy.application.module.race.bo

import com.mooncademy.application.external.cltoo.CltooClient
import com.mooncademy.application.external.cltoo.dto.CltooProduct
import com.mooncademy.application.external.cltoo.dto.CltooProductSearchQuery
import com.mooncademy.application.external.cltoo.enums.CltooProductLanguage
import com.mooncademy.application.module.race.entity.Race
import com.mooncademy.application.module.race.enums.RaceSource
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

@Component
class CltooRaceProvider(
    private val cltooClient: CltooClient,
    @Value("\${app.external.cltoo.site-url}") private val cltooSiteUrl: String,
) : RaceProvider {
    override fun fetchRaces(): List<Race> =
        cltooClient.getProducts(
            CltooProductSearchQuery(
                size = PAGE_SIZE,
                categoryRace = true,
                categoryRunGyeongGi = false,
                language = CltooProductLanguage.KOREAN,
            ),
        ).content.map { it.toRace() }

    private fun CltooProduct.toRace(): Race =
        Race(
            name = contestName?.takeIf { it.isNotBlank() } ?: title,
            location = contestAddress!!,
            startAt = contestDate!!.atStartOfDay(),
            imageUrl = images
                .filter { it.imageType == PRODUCT_IMAGE_TYPE }
                .minByOrNull { it.orderNum ?: Int.MAX_VALUE }
                ?.imageUrl,
            registrationStartDate = applyStartDate,
            registrationEndDate = applyEndDate,
            registrationUrl = "$cltooSiteUrl/ko/product/$id",
            source = RaceSource.CLTOO,
            sourceId = id,
        )

    companion object {
        private const val PAGE_SIZE = 500

        private const val PRODUCT_IMAGE_TYPE = "PRODUCT"
    }
}
