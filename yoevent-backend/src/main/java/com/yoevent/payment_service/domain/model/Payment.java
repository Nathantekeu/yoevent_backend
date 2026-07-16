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
/** Domain model: Payment. Pure POJO — no framework dependencies. */
public class Payment {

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

    private UUID userId;

    private UUID eventId;

    private Long version;

}