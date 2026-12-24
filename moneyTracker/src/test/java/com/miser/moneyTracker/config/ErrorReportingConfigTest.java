package com.miser.moneyTracker.config;

import com.miser.moneyTracker.filter.RequestIdFilter;
import io.sentry.SentryEvent;
import io.sentry.protocol.Request;
import io.sentry.protocol.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ErrorReportingConfigTest {

    @Test
    @DisplayName("strips credentials, bodies and identity and tags the request id")
    void stripsCredentialsBodiesAndIdentityAndTagsTheRequestId() {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Authorization", "Bearer eyJ.secret");
        headers.put("Cookie", "s=1");
        headers.put("Accept", "application/json");
        Request request = new Request();
        request.setHeaders(headers);
        request.setCookies("s=1");
        request.setData("password=hunter2");
        request.setQueryString("password=hunter2");
        request.setEnvs(Map.of("REMOTE_ADDR", "203.0.113.9"));
        User user = new User();
        user.setEmail("user@example.com");
        user.setIpAddress("203.0.113.9");
        SentryEvent event = new SentryEvent();
        event.setRequest(request);
        event.setUser(user);
        event.setServerName("prod-host-1");

        MDC.put(RequestIdFilter.MDC_KEY, "req-12345678");
        try {
            SentryEvent out = ErrorReportingConfig.scrub(event);
            assertEquals(Map.of("Accept", "application/json"), out.getRequest().getHeaders());
            assertNull(out.getRequest().getCookies());
            assertNull(out.getRequest().getData());
            assertNull(out.getRequest().getQueryString());
            assertNull(out.getRequest().getEnvs());
            assertNull(out.getUser());
            assertNull(out.getServerName());
            assertEquals("req-12345678", out.getTag("request_id"));
        } finally {
            MDC.remove(RequestIdFilter.MDC_KEY);
        }
    }
}
