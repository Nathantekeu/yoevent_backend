package com.yoevent.payment_service.infrastructure.client;

import com.yoevent.payment_service.domain.port.out.TicketingServicePort;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component("paymentTicketingServiceAdapter")
@RequiredArgsConstructor
@Slf4j
public class RestTemplateTicketingServiceAdapter implements TicketingServicePort {

    private final RestTemplate restTemplate;

    @Value("${services.ticketing.url:http://ticketing-service:8080}")
    private String ticketingServiceUrl;

    @Override
    @CircuitBreaker(name = "ticketing-service", fallbackMethod = "getTotalPlatformFeesFallback")
    public BigDecimal getTotalPlatformFees() {
        BigDecimal total = restTemplate.getForObject(
                ticketingServiceUrl + "/api/v1/orders/platform-fees/total", BigDecimal.class);
        return total != null ? total : BigDecimal.ZERO;
    }

    @SuppressWarnings("unused")
    private BigDecimal getTotalPlatformFeesFallback(Throwable t) {
        log.warn("Could not fetch platform fees from ticketing-service: {}", t.getMessage());
        return BigDecimal.ZERO;
    }

    @Override
    @CircuitBreaker(name = "ticketing-service", fallbackMethod = "getOrderOwnerIdFallback")
    @SuppressWarnings("unchecked")
    public Optional<UUID> getOrderOwnerId(UUID orderId) {
        Map<String, Object> result = restTemplate.getForObject(
                ticketingServiceUrl + "/api/v1/orders/" + orderId + "/owner", Map.class);
        if (result == null || result.get("userId") == null) {
            return Optional.empty();
        }
        return Optional.of(UUID.fromString(result.get("userId").toString()));
    }

    @SuppressWarnings("unused")
    private Optional<UUID> getOrderOwnerIdFallback(UUID orderId, Throwable t) {
        log.warn("Could not fetch order {} owner from ticketing-service: {}", orderId, t.getMessage());
        return Optional.empty();
    }
}
