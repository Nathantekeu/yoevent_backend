package com.yoevent.ticketing_service.infrastructure.web.dto;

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
public class OrderResponse {
    private UUID orderId;
    private UUID tenantId;
    private UUID userId;
    private UUID eventId;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal platformFee;
    private String status;
    private LocalDateTime createdAt;
}