package com.yoevent.auth_service.infrastructure.web.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommissionSettingsResponse {
    private BigDecimal baseCommissionRate;
    private BigDecimal premiumCommissionFlatFee;
    private LocalDateTime updatedAt;
}
