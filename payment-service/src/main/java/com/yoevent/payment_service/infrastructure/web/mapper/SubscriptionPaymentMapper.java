package com.yoevent.payment_service.infrastructure.web.mapper;

import com.yoevent.payment_service.infrastructure.web.dto.SubscriptionPaymentRequest;
import com.yoevent.payment_service.infrastructure.web.dto.SubscriptionPaymentResponse;
import com.yoevent.payment_service.infrastructure.persistence.entity.SubscriptionPayment;
import java.time.LocalDateTime;


public class SubscriptionPaymentMapper {

    public static SubscriptionPayment toEntity(SubscriptionPaymentRequest dto) {
        if (dto == null) {
            return null;
        }

        return SubscriptionPayment.builder()
                .tenantId(dto.getTenantId())
                .planId(dto.getPlanId())
                .amount(dto.getAmount())
                .currency(dto.getCurrency() != null ? dto.getCurrency() : "USD")
                .provider(dto.getProvider() != null ? dto.getProvider() : "stripe")
                .createdAt(LocalDateTime.now())
                .status("PENDING")
                .build();
    }

    public static SubscriptionPaymentResponse toDto(SubscriptionPayment entity) {
        if (entity == null) {
            return null;
        }

        return SubscriptionPaymentResponse.builder()
                .id(entity.getId())
                .tenantId(entity.getTenantId())
                .planId(entity.getPlanId())
                .amount(entity.getAmount())
                .currency(entity.getCurrency())
                .provider(entity.getProvider())
                .status(entity.getStatus())
                .stripeSubscriptionId(entity.getStripeSubscriptionId())
                .currentPeriodStart(entity.getCurrentPeriodStart())
                .currentPeriodEnd(entity.getCurrentPeriodEnd())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}