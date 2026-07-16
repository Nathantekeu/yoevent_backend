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
public class PaymentRequest {
    private UUID orderId;
    private UUID tenantId;
    private BigDecimal amount;
    private String currency;
    private String method;
    private String provider;
    private String providerReference;
    private String status;
    private LocalDateTime paidAt;
    /** Pre-calculated platform commission in the order's currency (e.g. 5.00). Used as Stripe applicationFeeAmount on destination charges. */
    private BigDecimal applicationFeeAmount;
    /** Phone number for Mobile Money payments — must include country code (e.g. 237677123456). */
    private String phoneNumber;
    private UUID userId;
}