package com.yoevent.payment_service.infrastructure.web.mapper;

import com.yoevent.payment_service.domain.model.PlatformWithdrawal;
import com.yoevent.payment_service.infrastructure.web.dto.PlatformWithdrawalResponse;

public class PlatformWithdrawalMapper {

    public static PlatformWithdrawalResponse toResponse(PlatformWithdrawal domain) {
        if (domain == null) return null;
        return PlatformWithdrawalResponse.builder()
                .withdrawalId(domain.getWithdrawalId())
                .amount(domain.getAmount())
                .note(domain.getNote())
                .recordedAt(domain.getRecordedAt())
                .tenantId(domain.getTenantId())
                .build();
    }
}
