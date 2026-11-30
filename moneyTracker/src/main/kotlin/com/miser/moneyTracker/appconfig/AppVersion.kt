package com.miser.moneyTracker.appconfig

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.filter.OncePerRequestFilter

/** Dotted numeric versions ("1.4.2"); missing parts count as 0, suffixes like "+7" or "-beta" are ignored. */
data class AppVersion(val parts: List<Int>) : Comparable<AppVersion> {
    override fun compareTo(other: AppVersion): Int {
        for (i in 0 until maxOf(parts.size, other.parts.size)) {
            val c = parts.getOrElse(i) { 0 }.compareTo(other.parts.getOrElse(i) { 0 })
            if (c != 0) return c
        }
        return 0
    }

    override fun toString() = parts.joinToString(".")

    companion object {
        private val PATTERN = Regex("^\\d{1,6}(\\.\\d{1,6}){0,3}")
        fun parse(raw: String?): AppVersion? {
            val match = raw?.trim()?.let(PATTERN::find) ?: return null
            return AppVersion(match.value.split('.').map(String::toInt))
        }
    }
}

data class StoreLinks(val android: String?, val ios: String?)

/** Public client configuration: lets old app builds know they must update. */
data class ClientConfig(
    val minSupportedVersion: String,
    val latestVersion: String?,
    val storeUrls: StoreLinks,
)

@Component
class ClientVersionPolicy(
    @Value("\${app.client.min-version:0.0.0}") minVersion: String,
    @Value("\${app.client.latest-version:}") latestVersion: String,
    @Value("\${app.client.android-store-url:}") private val androidUrl: String,
    @Value("\${app.client.ios-store-url:}") private val iosUrl: String,
) {
    val minimum: AppVersion = AppVersion.parse(minVersion)
        ?: throw IllegalStateException("app.client.min-version must look like 1.2.3")
    val latest: AppVersion? = AppVersion.parse(latestVersion)

    fun config() = ClientConfig(minimum.toString(), latest?.toString(),
        StoreLinks(androidUrl.ifBlank { null }, iosUrl.ifBlank { null }))

    /** Clients that don't send a version (web, scripts) are never blocked. */
    fun isTooOld(reported: String?): Boolean = AppVersion.parse(reported)?.let { it < minimum } ?: false
}

@RestController
@RequestMapping("/api/app/config")
@io.swagger.v3.oas.annotations.security.SecurityRequirements // public: no token needed
class ClientConfigController(private val policy: ClientVersionPolicy) {
    /** Public: minimum supported and latest app versions plus store links. */
    @GetMapping
    fun config() = policy.config()
}

/**
 * Rejects API calls from app builds older than the minimum with
 * 426 Upgrade Required, before authentication runs, so outdated clients get a
 * clear "update the app" signal instead of confusing errors.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
class ClientVersionFilter(private val policy: ClientVersionPolicy) : OncePerRequestFilter() {

    override fun shouldNotFilter(request: HttpServletRequest): Boolean {
        val path = request.requestURI.removePrefix(request.contextPath)
        return !path.startsWith("/api/") || path == "/api/app/config"
    }

    override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, chain: FilterChain) {
        if (policy.isTooOld(request.getHeader(HEADER))) {
            response.status = 426
            response.contentType = "application/json"
            response.writer.write(
                """{"status":426,"code":"UPGRADE_REQUIRED","minSupportedVersion":"${policy.minimum}",""" +
                    """"message":"This version of Miser is no longer supported. Please update the app."}"""
            )
            return
        }
        chain.doFilter(request, response)
    }

    companion object {
        const val HEADER = "X-App-Version"
    }
}
