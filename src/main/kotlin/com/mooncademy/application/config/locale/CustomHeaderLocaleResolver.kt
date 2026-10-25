package com.mooncademy.application.config.locale

import jakarta.servlet.http.HttpServletRequest
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver
import java.util.Locale

class CustomHeaderLocaleResolver(
    private val headerName: String = "X-Clrew-Language",
    defaultLocale: Locale = Locale.KOREAN,
) : AcceptHeaderLocaleResolver() {

    init {
        setDefaultLocale(defaultLocale)
    }

    override fun resolveLocale(request: HttpServletRequest): Locale {
        // 커스텀 헤더 우선
        request.getHeader(headerName)?.takeIf { it.isNotBlank() }?.let {
            return Locale.forLanguageTag(it)
        }
        // 없으면 Accept-Language 헤더
        return super.resolveLocale(request)
    }
}
