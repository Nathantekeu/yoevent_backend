package com.yoevent.payment_service.infrastructure.web.mapper;

import com.yoevent.payment_service.infrastructure.web.dto.PaymentRequest;
import com.yoevent.payment_service.infrastructure.web.dto.PaymentResponse;
import com.yoevent.payment_service.infrastructure.persistence.entity.Payment;


public class PaymentMapper {

    public static PaymentResponse toDto(Payment entity) {
        if (entity == null) return null;
        PaymentResponse dto = new PaymentResponse();
        dto.setPaymentId(entity.getPaymentId());
        dto.setOrderId(entity.getOrderId());
        dto.setTenantId(entity.getTenantId());
        dto.setAmount(entity.getAmount());
        dto.setCurrency(entity.getCurrency());
        dto.setMethod(entity.getMethod());
        dto.setProvider(entity.getProvider());
        dto.setProviderReference(entity.getProviderReference());
        dto.setStatus(entity.getStatus());
        dto.setPaidAt(entity.getPaidAt());
        return dto;
    }

    public static Payment toEntity(PaymentRequest request) {
        if (request == null) return null;
        Payment entity = new Payment();
        entity.setOrderId(request.getOrderId());
        entity.setTenantId(request.getTenantId());
        entity.setAmount(request.getAmount());
        entity.setCurrency(request.getCurrency());
        entity.setMethod(request.getMethod());
        entity.setProvider(request.getProvider());
        entity.setProviderReference(request.getProviderReference());
        entity.setStatus(request.getStatus());
        entity.setPaidAt(request.getPaidAt());
        return entity;
    }
}