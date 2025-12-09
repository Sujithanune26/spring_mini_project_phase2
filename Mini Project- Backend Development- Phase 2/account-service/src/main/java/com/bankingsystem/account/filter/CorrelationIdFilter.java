package com.bankingsystem.account.filter;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;

@Component
public class CorrelationIdFilter implements Filter {

    public static final String HEADER_NAME = "X-Correlation-Id";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String corrId = req.getHeader(HEADER_NAME);

        // If client didn't send correlation ID, generate one
        if (corrId == null || corrId.isEmpty()) {
            corrId = UUID.randomUUID().toString();
        }

        // Put into MDC so it appears in logs
        MDC.put("correlationId", corrId);

        // Also send it back in response header
        res.setHeader(HEADER_NAME, corrId);

        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove("correlationId");
        }
    }
}
