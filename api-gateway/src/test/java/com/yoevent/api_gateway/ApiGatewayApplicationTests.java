package com.yoevent.api_gateway;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.yoevent.api_gateway.filter.JwtHeaderFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiGatewayApplicationTests {

    @Autowired
    private JwtHeaderFilter jwtHeaderFilter;

    @Autowired
    private MockMvc mockMvc;

    private static final String TEST_SECRET = "defaultSecretKeyWithAtLeast256BitsLength1234567890";

    @Test
    void contextLoads() {
        assertNotNull(jwtHeaderFilter);
    }

    @Test
    void unauthenticatedMutatingRequestReturns401() throws Exception {
        mockMvc.perform(post("/api/v1/events"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testHeaderSanitizationWithoutJwt() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-User-Id", "spoofed-user-id");
        request.addHeader("X-User-Roles", "SUPER_ADMIN");
        request.addHeader("X-Tenant-Id", "spoofed-tenant-id");
        request.addHeader("Some-Other-Header", "allowed-value");

        MockHttpServletResponse response = new MockHttpServletResponse();

        jwtHeaderFilter.doFilter(request, response, new FilterChain() {
            @Override
            public void doFilter(ServletRequest req, ServletResponse res) {
                HttpServletRequest wrapped = (HttpServletRequest) req;
                
                // Sanitized headers must be null
                assertNull(wrapped.getHeader("X-User-Id"));
                assertNull(wrapped.getHeader("X-User-Roles"));
                assertNull(wrapped.getHeader("X-Tenant-Id"));
                
                // Other headers must remain unaffected
                assertEquals("allowed-value", wrapped.getHeader("Some-Other-Header"));

                // Enumeration checks
                assertFalse(Collections.list(wrapped.getHeaderNames()).stream()
                        .anyMatch(name -> name.equalsIgnoreCase("X-User-Id")));
                assertFalse(wrapped.getHeaders("X-User-Id").hasMoreElements());
            }
        });
    }

    @Test
    void testHeaderSanitizationWithJwt() throws Exception {
        String token = generateJwtToken("user-123", "tenant-456", "ROLE_USER", TEST_SECRET);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        request.addHeader("X-User-Roles", "SUPER_ADMIN"); // Spoofed header
        request.addHeader("Some-Other-Header", "allowed-value");

        MockHttpServletResponse response = new MockHttpServletResponse();

        jwtHeaderFilter.doFilter(request, response, new FilterChain() {
            @Override
            public void doFilter(ServletRequest req, ServletResponse res) {
                HttpServletRequest wrapped = (HttpServletRequest) req;

                // Injected headers from JWT must be present
                assertEquals("user-123", wrapped.getHeader("X-User-Id"));
                assertEquals("tenant-456", wrapped.getHeader("X-Tenant-Id"));
                assertEquals("ROLE_USER", wrapped.getHeader("X-User-Roles"));
                assertEquals("PRO", wrapped.getHeader("X-Plan-Tier"));
                assertEquals("ORGANIZATION", wrapped.getHeader("X-Tenant-Type"));

                // Other headers must remain unaffected
                assertEquals("allowed-value", wrapped.getHeader("Some-Other-Header"));

                // Spoofed content must not leak through
                assertNotEquals("SUPER_ADMIN", wrapped.getHeader("X-User-Roles"));
            }
        });
    }

    private String generateJwtToken(String subject, String tenantId, String scope, String secret) throws Exception {
        JWSSigner signer = new MACSigner(secret.getBytes());
        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                .subject(subject)
                .claim("tenantId", tenantId)
                .claim("scope", scope)
                .claim("planTier", "PRO")
                .claim("tenantType", "ORGANIZATION")
                .build();
        SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claimsSet);
        signedJWT.sign(signer);
        return signedJWT.serialize();
    }
}