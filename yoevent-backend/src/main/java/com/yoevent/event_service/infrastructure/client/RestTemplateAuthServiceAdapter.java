package com.yoevent.event_service.infrastructure.client;

import com.yoevent.event_service.domain.port.out.AuthServicePort;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.UUID;

@Component("eventAuthServiceAdapter")
@RequiredArgsConstructor
@Slf4j
public class RestTemplateAuthServiceAdapter implements AuthServicePort {

    private final RestTemplate restTemplate;

    @Value("${services.auth.url:http://localhost:8081}")
    private String authServiceUrl;

    @Override
    @CircuitBreaker(name = "auth-service", fallbackMethod = "getTenantLimitsFallback")
    @SuppressWarnings("unchecked")
    public TenantLimits getTenantLimits(UUID tenantId) {
        Map<String, Object> body = restTemplate.getForObject(
                authServiceUrl + "/api/v1/tenants/" + tenantId + "/limits", Map.class);
        if (body == null) {
            return defaults();
        }
        return new TenantLimits(
                (String) body.get("planName"),
                intVal(body.get("maxEvents")),
                intVal(body.get("maxUsers")),
                intVal(body.get("maxAttendeesPerEvent")));
    }

    @SuppressWarnings("unused")
    private TenantLimits getTenantLimitsFallback(UUID tenantId, Throwable t) {
        log.warn("Auth service unavailable for tenant {}: {}", tenantId, t.getMessage());
        return defaults();
    }

    private static TenantLimits defaults() {
        return new TenantLimits("FREE", 3, 1, 100);
    }

    private static Integer intVal(Object v) {
        if (v == null) return null;
        if (v instanceof Number n) return n.intValue();
        return Integer.parseInt(v.toString());
    }
}
