package com.yoevent.ticketing_service.infrastructure.web.mapper;

import com.yoevent.ticketing_service.domain.model.Order;
import com.yoevent.ticketing_service.infrastructure.web.dto.OrderRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.OrderResponse;

public class OrderMapper {

    public static OrderResponse toResponse(Order domain) {
        if (domain == null) return null;
        OrderResponse dto = new OrderResponse();
        dto.setOrderId(domain.getOrderId());
        dto.setTenantId(domain.getTenantId());
        dto.setUserId(domain.getUserId());
        dto.setEventId(domain.getEventId());
        dto.setTotalAmount(domain.getTotalAmount());
        dto.setDiscountAmount(domain.getDiscountAmount());
        dto.setPlatformFee(domain.getPlatformFee());
        dto.setStatus(domain.getStatus());
        dto.setCreatedAt(domain.getCreatedAt());
        return dto;
    }

    public static Order toDomain(OrderRequest request) {
        if (request == null) return null;
        return Order.builder()
                .tenantId(request.getTenantId())
                .userId(request.getUserId())
                .eventId(request.getEventId())
                .totalAmount(request.getTotalAmount())
                .discountAmount(request.getDiscountAmount())
                .platformFee(request.getPlatformFee())
                .status(request.getStatus())
                .build();
    }
}
