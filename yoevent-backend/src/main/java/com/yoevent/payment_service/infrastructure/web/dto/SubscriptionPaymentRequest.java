package com.yoevent.payment_service.infrastructure.web.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.UUID;


@Data
public class SubscriptionPaymentRequest {
    private UUID tenantId;
    private UUID planId;
    private BigDecimal amount;
    private String currency;
    private String provider;
    private String paymentMethodId; // Token or payment method ID for Stripe
    private String phoneNumber; // MTN/Orange Mobile Money number
}