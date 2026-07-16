package com.yoevent.payment_service.infrastructure.web.mapper;

import com.yoevent.payment_service.domain.model.Refund;
import com.yoevent.payment_service.infrastructure.web.dto.RefundRequest;
import com.yoevent.payment_service.infrastructure.web.dto.RefundResponse;

public class RefundMapper {

    public static RefundResponse toResponse(Refund domain) {
        if (domain == null) return null;
        RefundResponse dto = new RefundResponse();
        dto.setRefundId(domain.getRefundId());
        dto.setPaymentId(domain.getPayment() != null ? domain.getPayment().getPaymentId() : null);
        dto.setAmount(domain.getAmount());
        dto.setReason(domain.getReason());
        dto.setStatus(domain.getStatus());
        dto.setProcessedAt(domain.getProcessedAt());
        dto.setTenantId(domain.getTenantId());
        dto.setUserId(domain.getUserId());
        return dto;
    }

    public static Refund toDomain(RefundRequest request) {
        if (request == null) return null;
        return Refund.builder()
                .amount(request.getAmount())
                .reason(request.getReason())
                .status(request.getStatus())
                .processedAt(request.getProcessedAt())
                .userId(request.getUserId())
                .build();
    }
}
