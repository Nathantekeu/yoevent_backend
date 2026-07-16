package com.yoevent.payment_service.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlatformWithdrawalResponse {
    private UUID withdrawalId;
    private BigDecimal amount;
    private String note;
    private LocalDateTime recordedAt;
    private UUID tenantId;
}
