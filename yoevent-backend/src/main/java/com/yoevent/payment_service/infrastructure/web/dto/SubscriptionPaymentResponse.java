package com.yoevent.payment_service.infrastructure.web.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;


@Data
@Builder
public class SubscriptionPaymentResponse {
    private UUID id;
    private UUID tenantId;
    private UUID planId;
    private BigDecimal amount;
    private String currency;
    private String provider;
    private String status;
    private String clientSecret;
    private String stripeSubscriptionId;
    private LocalDateTime currentPeriodStart;
    private LocalDateTime currentPeriodEnd;
    private LocalDateTime createdAt;
}