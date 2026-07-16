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
/** Domain model: Refund. Pure POJO — no framework dependencies. */
public class Refund {
    private UUID tenantId;


    private UUID refundId;

    private Payment payment;

    private BigDecimal amount;

    private String reason;

    private String status;

    private LocalDateTime processedAt;

    private UUID userId;
}