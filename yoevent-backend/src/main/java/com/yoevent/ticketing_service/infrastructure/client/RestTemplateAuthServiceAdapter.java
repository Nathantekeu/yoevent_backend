package com.yoevent.ticketing_service.infrastructure.client;

import com.yoevent.ticketing_service.domain.port.out.AuthServicePort;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Component("ticketingAuthServiceAdapter")
@RequiredArgsConstructor
@Slf4j
public class RestTemplateAuthServiceAdapter implements AuthServicePort {

    private final RestTemplate restTemplate;

    @Value("${services.auth.url}")
    private String authServiceUrl;

    @Override
    @CircuitBreaker(name = "auth-service", fallbackMethod = "getCommissionSettingsFallback")
    public CommissionSettings getCommissionSettings() {
        CommissionDto settings = restTemplate.getForObject(
                authServiceUrl + "/api/v1/platforms/commission", CommissionDto.class);
        if (settings == null) {
            return new CommissionSettings(BigDecimal.ZERO, BigDecimal.ZERO);
        }
        return new CommissionSettings(settings.baseCommissionRate, settings.premiumCommissionFlatFee);
    }

    @SuppressWarnings("unused")
    private CommissionSettings getCommissionSettingsFallback(Throwable t) {
        log.warn("Could not fetch commission settings: {}", t.getMessage());
        return new CommissionSettings(BigDecimal.ZERO, BigDecimal.ZERO);
    }

    @Override
    @CircuitBreaker(name = "auth-service", fallbackMethod = "getTenantLimitsFallback")
    @SuppressWarnings("unchecked")
    public TenantLimits getTenantLimits(UUID tenantId) {
        Map<String, Object> body = restTemplate.getForObject(
                authServiceUrl + "/api/v1/tenants/" + tenantId + "/limits", Map.class);
        if (body == null) return new TenantLimits("FREE", 3, 1, 100);
        return new TenantLimits(
                (String) body.get("planName"),
                intVal(body.get("maxEvents")),
                intVal(body.get("maxUsers")),
                intVal(body.get("maxAttendeesPerEvent")));
    }

    @SuppressWarnings("unused")
    private TenantLimits getTenantLimitsFallback(UUID tenantId, Throwable t) {
        log.warn("Could not fetch tenant limits for {}: {}", tenantId, t.getMessage());
        return new TenantLimits("FREE", 3, 1, 100);
    }

    private static Integer intVal(Object v) {
        if (v == null) return null;
        if (v instanceof Number n) return n.intValue();
        return Integer.parseInt(v.toString());
    }

    private static class CommissionDto {
        public BigDecimal baseCommissionRate;
        public BigDecimal premiumCommissionFlatFee;
    }
}
