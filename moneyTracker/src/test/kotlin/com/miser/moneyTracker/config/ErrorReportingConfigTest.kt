package com.miser.moneyTracker.config

import com.miser.moneyTracker.filter.RequestIdFilter
import io.sentry.SentryEvent
import io.sentry.protocol.Request
import io.sentry.protocol.User
import org.junit.jupiter.api.Test
import org.slf4j.MDC
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ErrorReportingConfigTest {

    @Test
    fun `strips credentials, bodies and identity and tags the request id`() {
        val event = SentryEvent().apply {
            request = Request().apply {
                headers = mapOf("Authorization" to "Bearer eyJ.secret", "Cookie" to "s=1", "Accept" to "application/json")
                cookies = "s=1"
                data = "password=hunter2"
                queryString = "password=hunter2"
                envs = mapOf("REMOTE_ADDR" to "203.0.113.9")
            }
            user = User().apply { email = "user@example.com"; ipAddress = "203.0.113.9" }
            serverName = "prod-host-1"
        }
        MDC.put(RequestIdFilter.MDC_KEY, "req-12345678")
        try {
            val out = ErrorReportingConfig.scrub(event)
            assertEquals(mapOf("Accept" to "application/json"), out.request?.headers)
            assertNull(out.request?.cookies)
            assertNull(out.request?.data)
            assertNull(out.request?.queryString)
            assertNull(out.request?.envs)
            assertNull(out.user)
            assertNull(out.serverName)
            assertEquals("req-12345678", out.getTag("request_id"))
        } finally {
            MDC.remove(RequestIdFilter.MDC_KEY)
        }
    }
}
