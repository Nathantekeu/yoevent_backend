package com.yoevent.payment_service.infrastructure.web.mapper;

import com.yoevent.payment_service.domain.model.TenantWithdrawal;
import com.yoevent.payment_service.infrastructure.web.dto.TenantWithdrawalResponse;

public class TenantWithdrawalMapper {

    public static TenantWithdrawalResponse toResponse(TenantWithdrawal domain) {
        if (domain == null) return null;
        return TenantWithdrawalResponse.builder()
                .withdrawalId(domain.getWithdrawalId())
                .tenantId(domain.getTenantId())
                .amount(domain.getAmount())
                .currency(domain.getCurrency())
                .provider(domain.getProvider())
                .status(domain.getStatus())
                .providerReference(domain.getProviderReference())
                .createdAt(domain.getCreatedAt())
                .build();
    }
}
