package com.yoevent.api_gateway.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.util.*;

/**
 * Decodes the Bearer JWT and injects X-User-Id, X-Tenant-Id and X-Plan-Tier
 * as request headers so downstream services don't need JWT knowledge.
 */
@Component
@Order(1)
@Slf4j
public class JwtHeaderFilter implements Filter {

    private final NimbusJwtDecoder jwtDecoder;

    public JwtHeaderFilter(
            @Value("${jwt.secret:defaultSecretKeyWithAtLeast256BitsLength1234567890}") String secret) {
        SecretKeySpec key = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
        this.jwtDecoder = NimbusJwtDecoder.withSecretKey(key)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpReq = (HttpServletRequest) request;
        String authHeader = httpReq.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                Jwt jwt = jwtDecoder.decode(token);
                MutableRequest mutable = new MutableRequest(httpReq);
                mutable.addHeader("X-User-Id", jwt.getSubject());
                mutable.addHeader("X-Tenant-Id", jwt.getClaimAsString("tenantId"));
                mutable.addHeader("X-Plan-Tier", jwt.getClaimAsString("planTier"));
                mutable.addHeader("X-Tenant-Type", jwt.getClaimAsString("tenantType"));
                mutable.addHeader("X-User-Roles", jwt.getClaimAsString("scope"));
                chain.doFilter(mutable, response);
                return;
            } catch (JwtException e) {
                log.debug("Could not decode JWT: {}", e.getMessage());
            }
        }

        chain.doFilter(request, response);
    }

    /** Wraps HttpServletRequest to allow adding headers. */
    private static class MutableRequest extends HttpServletRequestWrapper {

        private final Map<String, String> extraHeaders = new LinkedHashMap<>();

        MutableRequest(HttpServletRequest request) {
            super(request);
        }

        void addHeader(String name, String value) {
            if (value != null) extraHeaders.put(name.toLowerCase(), value);
        }

        @Override
        public String getHeader(String name) {
            String val = extraHeaders.get(name.toLowerCase());
            return val != null ? val : super.getHeader(name);
        }

        @Override
        public Enumeration<String> getHeaders(String name) {
            if (extraHeaders.containsKey(name.toLowerCase())) {
                return Collections.enumeration(List.of(extraHeaders.get(name.toLowerCase())));
            }
            return super.getHeaders(name);
        }

        @Override
        public Enumeration<String> getHeaderNames() {
            List<String> names = Collections.list(super.getHeaderNames());
            names.addAll(extraHeaders.keySet());
            return Collections.enumeration(names);
        }
    }
}
