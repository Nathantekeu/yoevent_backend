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
public class CouponResponse {
    private UUID couponId;
    private UUID tenantId;
    private UUID eventId;
    private String code;
    private String type;
    private BigDecimal value;
    private Integer maxUses;
    private Integer usedCount;
    private LocalDateTime expiryDate;
    private UUID locationId;
}