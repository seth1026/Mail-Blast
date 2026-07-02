package com.mailblast.common.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Assigns a unique Correlation ID to every incoming HTTP request.
 *
 * - If the client sends {@code X-Correlation-ID} header, that value is used.
 * - Otherwise, a short random ID is generated.
 *
 * The ID is:
 * - Added to MDC (appears in every log line via the logging pattern)
 * - Echoed back in the response as {@code X-Correlation-ID}
 *
 * This enables full request tracing across logs.
 */
@Component
@Order(1)
public class CorrelationIdFilter extends OncePerRequestFilter {

    private static final String HEADER_NAME = "X-Correlation-ID";
    private static final String MDC_KEY     = "correlationId";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String correlationId = request.getHeader(HEADER_NAME);
        if (correlationId == null || correlationId.isBlank()) {
            // Use first 8 chars of UUID for brevity in logs
            correlationId = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        }

        MDC.put(MDC_KEY, correlationId);
        response.setHeader(HEADER_NAME, correlationId);

        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(MDC_KEY);  // Clean up after request completes
        }
    }
}
