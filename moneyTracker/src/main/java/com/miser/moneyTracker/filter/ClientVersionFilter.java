package com.miser.moneyTracker.filter;

import com.miser.moneyTracker.service.ClientVersionService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Rejects API calls from app builds older than the minimum with
 * 426 Upgrade Required, before authentication runs, so outdated clients get a
 * clear "update the app" signal instead of confusing errors.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
@RequiredArgsConstructor
public class ClientVersionFilter extends OncePerRequestFilter {

    public static final String HEADER = "X-App-Version";

    private final ClientVersionService clientVersionService;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        String path = uri.startsWith(contextPath) ? uri.substring(contextPath.length()) : uri;
        return !path.startsWith("/api/") || path.equals("/api/app/config");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (clientVersionService.isTooOld(request.getHeader(HEADER))) {
            response.setStatus(426);
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"status\":426,\"code\":\"UPGRADE_REQUIRED\",\"minSupportedVersion\":\"" + clientVersionService.getMinimum() + "\","
                            + "\"message\":\"This version of Miser is no longer supported. Please update the app.\"}");
            return;
        }
        chain.doFilter(request, response);
    }
}
