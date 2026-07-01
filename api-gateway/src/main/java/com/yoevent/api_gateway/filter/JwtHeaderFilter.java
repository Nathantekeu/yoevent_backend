package com.yoevent.api_gateway.filter;

import com.nimbusds.jwt.SignedJWT;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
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

    private static final Set<String> SANITIZED_HEADERS = Set.of(
            "x-user-id",
            "x-tenant-id",
            "x-plan-tier",
            "x-tenant-type",
            "x-user-roles"
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest http_req = (HttpServletRequest) request;
        MutableRequest mutable = new MutableRequest(http_req);

        String auth_header = http_req.getHeader("Authorization");

        if (auth_header != null && auth_header.startsWith("Bearer ")) {
            String token = auth_header.substring(7);
            try {
                SignedJWT signedJWT = SignedJWT.parse(token);
                var claims = signedJWT.getJWTClaimsSet();
                mutable.addHeader("X-User-Id", claims.getSubject());
                mutable.addHeader("X-Tenant-Id", claims.getStringClaim("tenantId"));
                mutable.addHeader("X-Plan-Tier", claims.getStringClaim("planTier"));
                mutable.addHeader("X-Tenant-Type", claims.getStringClaim("tenantType"));
                mutable.addHeader("X-User-Roles", claims.getStringClaim("scope"));
            } catch (Exception e) {
                log.debug("Could not parse JWT: {}", e.getMessage());
            }
        }

        chain.doFilter(mutable, response);
    }

    /** Wraps HttpServletRequest to allow adding headers and sanitizing incoming custom headers. */
    private static class MutableRequest extends HttpServletRequestWrapper {

        private final Map<String, String> extra_headers = new LinkedHashMap<>();

        MutableRequest(HttpServletRequest request) {
            super(request);
        }

        void addHeader(String name, String value) {
            if (value != null) extra_headers.put(name.toLowerCase(), value);
        }

        @Override
        public String getHeader(String name) {
            String lowercaseName = name.toLowerCase();
            if (extra_headers.containsKey(lowercaseName)) {
                return extra_headers.get(lowercaseName);
            }
            if (SANITIZED_HEADERS.contains(lowercaseName)) {
                return null;
            }
            return super.getHeader(name);
        }

        @Override
        public Enumeration<String> getHeaders(String name) {
            String lowercaseName = name.toLowerCase();
            if (extra_headers.containsKey(lowercaseName)) {
                return Collections.enumeration(List.of(extra_headers.get(lowercaseName)));
            }
            if (SANITIZED_HEADERS.contains(lowercaseName)) {
                return Collections.emptyEnumeration();
            }
            return super.getHeaders(name);
        }

        @Override
        public Enumeration<String> getHeaderNames() {
            List<String> names = new ArrayList<>();
            Enumeration<String> origNames = super.getHeaderNames();
            while (origNames.hasMoreElements()) {
                String origName = origNames.nextElement();
                if (!SANITIZED_HEADERS.contains(origName.toLowerCase())) {
                    names.add(origName);
                }
            }
            names.addAll(extra_headers.keySet());
            return Collections.enumeration(names);
        }
    }
}