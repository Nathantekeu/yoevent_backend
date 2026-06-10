package com.yoevent.ticketing_service.domain.model;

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
/** Domain model: Order. Pure POJO — no framework dependencies. */
public class Order {

    private UUID orderId;

    private UUID tenantId;

    private UUID userId;

    private UUID eventId;

    private BigDecimal totalAmount;

    private BigDecimal discountAmount;

    private String status;

    private BigDecimal platformFee;

    private LocalDateTime createdAt;

}