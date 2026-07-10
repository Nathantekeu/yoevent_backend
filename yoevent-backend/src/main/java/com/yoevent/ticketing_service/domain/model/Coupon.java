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
/** Domain model: Coupon. Pure POJO — no framework dependencies. */
public class Coupon {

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