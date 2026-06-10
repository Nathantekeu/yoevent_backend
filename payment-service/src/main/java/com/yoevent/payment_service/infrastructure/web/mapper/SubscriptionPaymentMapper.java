package com.yoevent.payment_service.infrastructure.web.mapper;

import com.yoevent.payment_service.domain.model.SubscriptionPayment;
import com.yoevent.payment_service.infrastructure.web.dto.SubscriptionPaymentRequest;
import com.yoevent.payment_service.infrastructure.web.dto.SubscriptionPaymentResponse;

import java.time.LocalDateTime;

public class SubscriptionPaymentMapper {

    public static SubscriptionPayment toDomain(SubscriptionPaymentRequest request) {
        if (request == null) return null;
        return SubscriptionPayment.builder()
                .tenantId(request.getTenantId())
                .planId(request.getPlanId())
                .amount(request.getAmount())
                .currency(request.getCurrency() != null ? request.getCurrency() : "USD")
                .provider(request.getProvider() != null ? request.getProvider() : "stripe")
                .createdAt(LocalDateTime.now())
                .status("PENDING")
                .build();
    }

    public static SubscriptionPaymentResponse toResponse(SubscriptionPayment domain) {
        if (domain == null) return null;
        return SubscriptionPaymentResponse.builder()
                .id(domain.getId())
                .tenantId(domain.getTenantId())
                .planId(domain.getPlanId())
                .amount(domain.getAmount())
                .currency(domain.getCurrency())
                .provider(domain.getProvider())
                .status(domain.getStatus())
                .stripeSubscriptionId(domain.getStripeSubscriptionId())
                .currentPeriodStart(domain.getCurrentPeriodStart())
                .currentPeriodEnd(domain.getCurrentPeriodEnd())
                .createdAt(domain.getCreatedAt())
                .build();
    }
}
