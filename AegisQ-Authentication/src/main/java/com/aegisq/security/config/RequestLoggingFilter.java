package com.aegisq.security.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Component
@Slf4j
public class RequestLoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String method = request.getMethod();
        String uri = request.getRequestURI();
        String remote = request.getRemoteAddr();

        Map<String, String> headers = Collections.list(request.getHeaderNames()).stream()
                .collect(Collectors.toMap(h -> h, request::getHeader, (a, b) -> a, TreeMap::new));

        // Mask Authorization header value if present
        if (headers.containsKey("authorization")) {
            String val = headers.get("authorization");
            headers.put("authorization", maskToken(val));
        } else if (headers.containsKey("Authorization")) {
            String val = headers.get("Authorization");
            headers.put("Authorization", maskToken(val));
        }

        log.info("Incoming request {} {} from {} headers={} ", method, uri, remote, headers);

        try {
            filterChain.doFilter(request, response);
        } finally {
            int status = response.getStatus();
            log.info("Completed request {} {} from {} with status={}", method, uri, remote, status);
        }
    }

    private String maskToken(String headerValue) {
        if (headerValue == null) return null;
        if (headerValue.startsWith("Bearer ")) {
            String token = headerValue.substring(7).trim();
            if (token.length() <= 10) return "Bearer *****";
            return "Bearer " + token.substring(0, 6) + "..." + token.substring(token.length() - 4);
        }
        // For other header types
        if (headerValue.length() <= 6) return "*****";
        return headerValue.substring(0, 3) + "..." + headerValue.substring(headerValue.length() - 3);
    }
}

