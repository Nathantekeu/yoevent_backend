package com.yoevent.payment_service.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
/** Domain model: SubscriptionPayment. Pure POJO — no framework dependencies. */
public class SubscriptionPayment {

    private UUID id;

    private UUID tenantId;

    private UUID planId;

    private BigDecimal amount;

    private String currency;

    private String provider;

    private String stripeCustomerId;

    private String stripeSubscriptionId;

    private String status;

    private String providerReference;

    private LocalDateTime currentPeriodStart;

    private LocalDateTime currentPeriodEnd;

    private LocalDateTime createdAt;

}