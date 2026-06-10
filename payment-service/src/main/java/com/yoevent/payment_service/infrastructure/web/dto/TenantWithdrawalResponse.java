package com.yoevent.payment_service.infrastructure.web.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantWithdrawalResponse {
    private UUID withdrawalId;
    private UUID tenantId;
    private BigDecimal amount;
    private String currency;
    private String provider;
    private String status;
    private String providerReference;
    private LocalDateTime createdAt;
}
