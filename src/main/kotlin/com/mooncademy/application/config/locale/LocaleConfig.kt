package com.mooncademy.application.config.locale

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.LocaleResolver
import java.util.Locale

/**
 * i18n(messages_ko/en.properties) 로케일 결정. 커스텀 헤더 우선, 없으면 Accept-Language, 기본 한국어.
 */
@Configuration
class LocaleConfig {

    @Bean
    fun localeResolver(): LocaleResolver =
        CustomHeaderLocaleResolver(
            headerName = "X-Clrew-Language",
            defaultLocale = Locale.KOREAN,
        )
}
