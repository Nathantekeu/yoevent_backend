package com.yoevent.ticketing_service.mapper;

import com.yoevent.ticketing_service.dto.OrderRequest;
import com.yoevent.ticketing_service.dto.OrderResponse;
import com.yoevent.ticketing_service.entity.Order;

public class OrderMapper {

    public static OrderResponse toDto(Order entity) {
        if (entity == null) return null;
        OrderResponse dto = new OrderResponse();
        dto.setOrderId(entity.getOrderId());
        dto.setTenantId(entity.getTenantId());
        dto.setUserId(entity.getUserId());
        dto.setEventId(entity.getEventId());
        dto.setTotalAmount(entity.getTotalAmount());
        dto.setDiscountAmount(entity.getDiscountAmount());
        dto.setStatus(entity.getStatus());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }

    public static Order toEntity(OrderRequest request) {
        if (request == null) return null;
        Order entity = new Order();
        entity.setTenantId(request.getTenantId());
        entity.setUserId(request.getUserId());
        entity.setEventId(request.getEventId());
        entity.setTotalAmount(request.getTotalAmount());
        entity.setDiscountAmount(request.getDiscountAmount());
        entity.setStatus(request.getStatus());
        return entity;
    }
}
