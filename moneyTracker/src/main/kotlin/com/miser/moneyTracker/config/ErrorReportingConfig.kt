package com.miser.moneyTracker.config

import io.sentry.Hint
import io.sentry.SentryEvent
import io.sentry.SentryOptions
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Last line of defence before an error report leaves the server: strips
 * credentials, cookies, request bodies, query strings and user identity, and
 * tags the event with the request id so it can be matched to the logs. Runs in
 * addition to send-default-pii=false.
 */
@Configuration
class ErrorReportingConfig {

    @Bean
    fun sentryBeforeSend(): SentryOptions.BeforeSendCallback = SentryOptions.BeforeSendCallback { event, _: Hint ->
        scrub(event)
    }

    companion object {
        private val SENSITIVE_HEADERS = setOf("authorization", "cookie", "set-cookie", "x-api-key", "proxy-authorization")

        fun scrub(event: SentryEvent): SentryEvent {
            event.request?.let { request ->
                request.headers = request.headers?.filterKeys { it.lowercase() !in SENSITIVE_HEADERS }
                request.cookies = null
                request.data = null
                request.queryString = null
                request.envs = null
            }
            event.user = null
            event.serverName = null
            org.slf4j.MDC.get(RequestIdFilter.MDC_KEY)?.let { event.setTag("request_id", it) }
            return event
        }
    }
}
