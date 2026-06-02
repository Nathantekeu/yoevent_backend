package com.yoevent.auth_service.infrastructure.web.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommissionSettingsRequest {
    private BigDecimal baseCommissionRate;
    private BigDecimal premiumCommissionFlatFee;
}
