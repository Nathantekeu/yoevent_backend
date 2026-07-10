package com.yoevent.payment_service.infrastructure.client;

import com.yoevent.payment_service.domain.port.out.TicketingServicePort;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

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
}
