package com.yoevent.payment_service.infrastructure.client;

import com.yoevent.payment_service.domain.port.out.AuthServicePort;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component("paymentAuthServiceAdapter")
@RequiredArgsConstructor
@Slf4j
public class RestTemplateAuthServiceAdapter implements AuthServicePort {

    private final RestTemplate restTemplate;

    @Value("${services.auth.url}")
    private String authServiceUrl;

    @Override
    @CircuitBreaker(name = "auth-service", fallbackMethod = "getTenantFallback")
    @SuppressWarnings("unchecked")
    public Optional<TenantInfo> getTenant(UUID tenantId) {
        if (tenantId == null) return Optional.empty();
        Map<String, Object> tenant = restTemplate.getForObject(
                authServiceUrl + "/api/v1/tenants/" + tenantId, Map.class);
        if (tenant == null) return Optional.empty();
        Object accountId = tenant.get("stripeAccountId");
        Object onboarded = tenant.get("stripeOnboardingComplete");
        return Optional.of(new TenantInfo(
                accountId != null ? accountId.toString() : null,
                Boolean.TRUE.equals(onboarded)));
    }

    @SuppressWarnings("unused")
    private Optional<TenantInfo> getTenantFallback(UUID tenantId, Throwable t) {
        log.warn("Could not fetch tenant {} from auth-service: {}", tenantId, t.getMessage());
        return Optional.empty();
    }

    @Override
    @CircuitBreaker(name = "auth-service", fallbackMethod = "getTenantSettingsFallback")
    @SuppressWarnings("unchecked")
    public Optional<Map<String, Object>> getTenantSettings(UUID tenantId) {
        Map<String, Object> settings = restTemplate.getForObject(
                authServiceUrl + "/api/v1/tenantsettingss/by-tenant/" + tenantId, Map.class);
        return Optional.ofNullable(settings);
    }

    @SuppressWarnings("unused")
    private Optional<Map<String, Object>> getTenantSettingsFallback(UUID tenantId, Throwable t) {
        log.error("Failed to retrieve tenant settings for {}", tenantId, t);
        return Optional.empty();
    }

    @Override
    @CircuitBreaker(name = "auth-service")
    public void upgradeTenantPlan(UUID tenantId, UUID planId) {
        String url = authServiceUrl + "/api/v1/tenants/" + tenantId + "/plan";
        Map<String, String> body = new HashMap<>();
        body.put("planId", planId.toString());
        restTemplate.postForObject(url, body, Object.class);
    }

    @Override
    @CircuitBreaker(name = "auth-service")
    public void downgradeTenantToFree(UUID tenantId) {
        String url = authServiceUrl + "/api/v1/tenants/" + tenantId + "/downgrade-to-free";
        restTemplate.postForObject(url, null, Object.class);
    }
}
