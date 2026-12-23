package com.miser.moneyTracker.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerMapping;

import java.io.IOException;

/**
 * One access-log line per API request on the {@code miser.http} logger: method,
 * route pattern, status and duration, with the request id from
 * {@link RequestIdFilter} in the MDC.
 *
 * <p>It logs the route pattern ({@code /api/accounts/{id}}), or the bare path
 * when no route matched, and never the query string, where a client might
 * wrongly put a password. Only {@code /api/**} is logged, so health probes
 * are skipped.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger HTTP = LoggerFactory.getLogger("miser.http");

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        long started = System.nanoTime();
        boolean failed = true;
        try {
            chain.doFilter(request, response);
            failed = false;
        } finally {
            // The route pattern; the bare path (never the query) when no route matched, e.g. a 401.
            Object matched = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
            String route = matched == null ? request.getRequestURI() : matched.toString();
            // An exception escaping the chain becomes a 500 after this filter.
            int status = failed ? 500 : response.getStatus();
            HTTP.atLevel(status >= 500 ? Level.WARN : Level.INFO)
                    .addKeyValue("http.request.method", request.getMethod())
                    .addKeyValue("url.path", route)
                    .addKeyValue("http.response.status_code", status)
                    .log("{} {} {} {}ms", request.getMethod(), route,
                            status, (System.nanoTime() - started) / 1_000_000);
        }
    }
}
