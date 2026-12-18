
package com.codewithcp12.auctionmanager.backend.common.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class CorrelationIdFilter extends OncePerRequestFilter {

    public static final String HEADER_NAME = "X-Correlation-ID";
    private static final String MDC_KEY = "correlationId";

    private static final Pattern UUID_PATTERN = Pattern.compile(
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"
    );
    private static final Logger log =
            LoggerFactory.getLogger(CorrelationIdFilter.class);

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String correlationId = getOrGenerateCorrelationId(request);

        try {
            MDC.put(MDC_KEY, correlationId);
            log.info(
                    "Incoming HTTP request: {} {}",
                    request.getMethod(),
                    request.getRequestURI()
            );

            response.setHeader(HEADER_NAME, correlationId);

            filterChain.doFilter(request, response);

        } finally {
            MDC.remove(MDC_KEY);
        }
    }

    private String getOrGenerateCorrelationId(HttpServletRequest request) {

        String incomingId = request.getHeader(HEADER_NAME);

        if (incomingId != null && UUID_PATTERN.matcher(incomingId).matches()) {
            return incomingId;
        }

        if (incomingId != null) {
            log.warn("Invalid correlation ID received. Generating a new ID.");
        }

        return UUID.randomUUID().toString();
    }
}
