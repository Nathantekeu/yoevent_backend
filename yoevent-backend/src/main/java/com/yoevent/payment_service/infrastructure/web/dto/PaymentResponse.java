package com.yoevent.payment_service.infrastructure.web.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;
import java.math.BigDecimal;
import java.time.LocalDateTime;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {
    private UUID paymentId;
    private UUID orderId;
    private UUID tenantId;
    private BigDecimal amount;
    private String currency;
    private String method;
    private String provider;
    private String providerReference;
    private String status;
    private LocalDateTime paidAt;
    private String clientSecret;
    private UUID userId;
}