package com.yoevent.payment_service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TenantWithdrawal {

    private UUID withdrawalId;
    private UUID tenantId;
    private BigDecimal amount;
    private String currency;
    private String provider;
    private String status;
    private String providerReference;
    private LocalDateTime createdAt;
}
