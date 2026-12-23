package com.miser.moneyTracker.config;

import com.miser.moneyTracker.metrics.MiserMetrics;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Answers rejected requests (401 without a valid token, 403 when access is
 * denied) and counts them in {@code miser.auth.failures}, so a spike of
 * failed sign-ins or probing shows up on the dashboard and in alerts. The
 * token itself is never logged.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthFailureHandlers implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final MiserMetrics metrics;
    // Same responses as before: a bare 401 without a token; the bearer-token
    // responses (with WWW-Authenticate) for a bad token or a denied request.
    private final AuthenticationEntryPoint bearerEntryPoint = new BearerTokenAuthenticationEntryPoint();
    private final AccessDeniedHandler bearerAccessDenied = new BearerTokenAccessDeniedHandler();

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException e)
            throws IOException, ServletException {
        if (request.getHeader("Authorization") == null) {
            metrics.authFailure("missing_token");
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            return;
        }
        metrics.authFailure("invalid_token");
        log.warn("Rejected request with an invalid token ({})", e.getClass().getSimpleName());
        bearerEntryPoint.commence(request, response, e);
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException e)
            throws IOException, ServletException {
        metrics.authFailure("forbidden");
        log.warn("Access denied: {}", e.getMessage());
        bearerAccessDenied.handle(request, response, e);
    }
}
