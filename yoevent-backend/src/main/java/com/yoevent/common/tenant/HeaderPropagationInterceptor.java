package com.yoevent.common.tenant;

import com.yoevent.common.security.SystemTokenProvider;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;

public class HeaderPropagationInterceptor implements ClientHttpRequestInterceptor {

    private final SystemTokenProvider systemTokenProvider;

    public HeaderPropagationInterceptor(SystemTokenProvider systemTokenProvider) {
        this.systemTokenProvider = systemTokenProvider;
    }

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
        // 1. Propagate Tenant ID
        String tenantId = TenantContext.getTenantId();
        if (tenantId != null && !tenantId.isBlank()) {
            request.getHeaders().set("X-Tenant-Id", tenantId);
        }

        // 2. Propagate Plan Tier
        String planTier = TenantContext.getPlanTier();
        if (planTier != null && !planTier.isBlank()) {
            request.getHeaders().set("X-Plan-Tier", planTier);
        }

        // 3. Propagate JWT Token (Authorization Header) — but never clobber an
        // Authorization header a caller has deliberately set for a third-party API
        // (e.g. CampayService's "Token <access-token>" scheme).
        if (request.getHeaders().containsKey("Authorization")) {
            return execution.execute(request, body);
        }

        String jwtToken = null;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            jwtToken = jwtAuth.getToken().getTokenValue();
        } else {
            // Fallback 1: Check RequestContextHolder for raw incoming Authorization header
            try {
                RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
                if (attrs instanceof ServletRequestAttributes servletAttrs) {
                    String authHeader = servletAttrs.getRequest().getHeader("Authorization");
                    if (authHeader != null && authHeader.startsWith("Bearer ")) {
                        jwtToken = authHeader.substring(7);
                    }
                }
            } catch (Exception ignored) {}
        }

        // Fallback 2: Generate short-lived System token if no user JWT is present (background thread context)
        if (jwtToken == null) {
            jwtToken = systemTokenProvider.generateSystemToken();
        }

        if (jwtToken != null) {
            request.getHeaders().set("Authorization", "Bearer " + jwtToken);
        }

        return execution.execute(request, body);
    }
}
