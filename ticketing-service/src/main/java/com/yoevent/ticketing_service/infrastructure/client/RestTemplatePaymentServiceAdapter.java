package com.yoevent.ticketing_service.infrastructure.client;

import com.yoevent.ticketing_service.domain.port.out.PaymentServicePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class RestTemplatePaymentServiceAdapter implements PaymentServicePort {

    private final RestTemplate restTemplate;

    @Value("${services.payment.url}")
    private String paymentServiceUrl;

    @Override
    public List<PaymentInfo> findSuccessfulPaymentsByOrderId(UUID orderId) {
        try {
            String url = paymentServiceUrl + "/api/v1/payments/by-order/" + orderId;
            ResponseEntity<PaymentDto[]> response = restTemplate.getForEntity(url, PaymentDto[].class);
            PaymentDto[] payments = response.getBody();
            if (payments == null) {
                return List.of();
            }
            return Arrays.stream(payments)
                    .filter(p -> "SUCCESSFUL".equalsIgnoreCase(p.status))
                    .map(p -> new PaymentInfo(p.paymentId, p.amount, p.status))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Failed to fetch payments for order {}: {}", orderId, e.getMessage());
            return List.of();
        }
    }

    @Override
    public void createRefund(UUID paymentId, BigDecimal amount, String reason) {
        RefundDto refund = new RefundDto(paymentId, amount, reason);
        restTemplate.postForObject(paymentServiceUrl + "/api/v1/refunds", refund, Object.class);
    }

    private static class PaymentDto {
        public UUID paymentId;
        public BigDecimal amount;
        public String status;
    }

    private static class RefundDto {
        public UUID paymentId;
        public BigDecimal amount;
        public String reason;

        RefundDto(UUID paymentId, BigDecimal amount, String reason) {
            this.paymentId = paymentId;
            this.amount = amount;
            this.reason = reason;
        }
    }
}
