package com.yoevent.payment_service.infrastructure.web.mapper;

import com.yoevent.payment_service.domain.model.Payment;
import com.yoevent.payment_service.infrastructure.web.dto.PaymentRequest;
import com.yoevent.payment_service.infrastructure.web.dto.PaymentResponse;

public class PaymentMapper {

    public static PaymentResponse toResponse(Payment domain) {
        if (domain == null) return null;
        PaymentResponse dto = new PaymentResponse();
        dto.setPaymentId(domain.getPaymentId());
        dto.setOrderId(domain.getOrderId());
        dto.setTenantId(domain.getTenantId());
        dto.setAmount(domain.getAmount());
        dto.setCurrency(domain.getCurrency());
        dto.setMethod(domain.getMethod());
        dto.setProvider(domain.getProvider());
        dto.setProviderReference(domain.getProviderReference());
        dto.setStatus(domain.getStatus());
        dto.setPaidAt(domain.getPaidAt());
        dto.setUserId(domain.getUserId());
        return dto;
    }

    public static Payment toDomain(PaymentRequest request) {
        if (request == null) return null;
        return Payment.builder()
                .orderId(request.getOrderId())
                .tenantId(request.getTenantId())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .method(request.getMethod())
                .provider(request.getProvider())
                .providerReference(request.getProviderReference())
                .status(request.getStatus())
                .paidAt(request.getPaidAt())
                .userId(request.getUserId())
                .build();
    }
}
