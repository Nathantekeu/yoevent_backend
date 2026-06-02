package com.yoevent.payment_service.infrastructure.web.mapper;

import com.yoevent.payment_service.infrastructure.web.dto.RefundRequest;
import com.yoevent.payment_service.infrastructure.web.dto.RefundResponse;
import com.yoevent.payment_service.infrastructure.persistence.entity.Refund;


public class RefundMapper {

    public static RefundResponse toDto(Refund entity) {
        if (entity == null) return null;
        RefundResponse dto = new RefundResponse();
        dto.setRefundId(entity.getRefundId());
        dto.setPaymentId(entity.getPayment() != null ? entity.getPayment().getPaymentId() : null);
        dto.setAmount(entity.getAmount());
        dto.setReason(entity.getReason());
        dto.setStatus(entity.getStatus());
        dto.setProcessedAt(entity.getProcessedAt());
        return dto;
    }

    public static Refund toEntity(RefundRequest request) {
        if (request == null) return null;
        Refund entity = new Refund();
        if (request.getPaymentId() != null) {
            com.yoevent.payment_service.infrastructure.persistence.entity.Payment related = new com.yoevent.payment_service.infrastructure.persistence.entity.Payment();
            related.setPaymentId(request.getPaymentId());
            entity.setPayment(related);
        }
        entity.setAmount(request.getAmount());
        entity.setReason(request.getReason());
        entity.setStatus(request.getStatus());
        entity.setProcessedAt(request.getProcessedAt());
        return entity;
    }
}