package com.miser.moneyTracker.config;

import com.miser.moneyTracker.filter.RequestIdFilter;

import io.sentry.SentryEvent;
import io.sentry.SentryOptions;
import io.sentry.protocol.Request;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Last line of defence before an error report leaves the server: strips
 * credentials, cookies, request bodies, query strings and user identity, and
 * tags the event with the request id so it can be matched to the logs. Runs in
 * addition to send-default-pii=false.
 */
@Configuration
public class ErrorReportingConfig {

    private static final Set<String> SENSITIVE_HEADERS =
            Set.of("authorization", "cookie", "set-cookie", "x-api-key", "proxy-authorization");

    @Bean
    public SentryOptions.BeforeSendCallback sentryBeforeSend() {
        return (event, hint) -> scrub(event);
    }

    public static SentryEvent scrub(SentryEvent event) {
        Request request = event.getRequest();
        if (request != null) {
            Map<String, String> headers = request.getHeaders();
            if (headers != null) {
                Map<String, String> kept = new LinkedHashMap<>();
                headers.forEach((name, value) -> {
                    if (!SENSITIVE_HEADERS.contains(name.toLowerCase(Locale.ROOT))) kept.put(name, value);
                });
                request.setHeaders(kept);
            } else {
                request.setHeaders(null);
            }
            request.setCookies(null);
            request.setData(null);
            request.setQueryString(null);
            request.setEnvs(null);
        }
        event.setUser(null);
        event.setServerName(null);
        String requestId = MDC.get(RequestIdFilter.MDC_KEY);
        if (requestId != null) event.setTag("request_id", requestId);
        return event;
    }
}
