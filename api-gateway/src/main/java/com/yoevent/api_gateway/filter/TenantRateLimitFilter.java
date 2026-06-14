package com.yoevent.api_gateway.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Simple per-tenant in-memory rate limiter (1000 req/min per tenant).
 */
@Component
@Order(2)
public class TenantRateLimitFilter extends OncePerRequestFilter {

    private static final int MAX_REQUESTS_PER_MINUTE = 1000;
    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {
        String tenantId = request.getHeader("X-Tenant-Id");
        if (tenantId != null && !tenantId.isBlank()) {
            long minute = System.currentTimeMillis() / 60_000;

            // Evict windows older than 2 minutes to prevent unbounded map growth
            windows.entrySet().removeIf(e -> {
                int sep = e.getKey().lastIndexOf(':');
                return sep > 0 && Long.parseLong(e.getKey().substring(sep + 1)) < minute - 1;
            });

            String key = tenantId + ":" + minute;
            Window window = windows.computeIfAbsent(key, k -> new Window());
            if (window.count.incrementAndGet() > MAX_REQUESTS_PER_MINUTE) {
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.getWriter().write("Rate limit exceeded for tenant");
                return;
            }
        }
        filterChain.doFilter(request, response);
    }

    private static class Window {
        final AtomicInteger count = new AtomicInteger(0);
    }
}
