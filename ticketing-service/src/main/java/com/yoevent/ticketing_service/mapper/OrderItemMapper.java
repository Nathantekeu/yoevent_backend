package com.yoevent.ticketing_service.mapper;

import com.yoevent.ticketing_service.dto.OrderItemRequest;
import com.yoevent.ticketing_service.dto.OrderItemResponse;
import com.yoevent.ticketing_service.entity.OrderItem;

public class OrderItemMapper {

    public static OrderItemResponse toDto(OrderItem entity) {
        if (entity == null) return null;
        OrderItemResponse dto = new OrderItemResponse();
        dto.setItemId(entity.getItemId());
        dto.setOrderId(entity.getOrder() != null ? entity.getOrder().getOrderId() : null);
        dto.setTicketTypeId(entity.getTicketType() != null ? entity.getTicketType().getTicketId() : null);
        dto.setQuantity(entity.getQuantity());
        dto.setUnitPrice(entity.getUnitPrice());
        dto.setSubtotal(entity.getSubtotal());
        return dto;
    }

    public static OrderItem toEntity(OrderItemRequest request) {
        if (request == null) return null;
        OrderItem entity = new OrderItem();
        if (request.getOrderId() != null) {
            com.yoevent.ticketing_service.entity.Order related = new com.yoevent.ticketing_service.entity.Order();
            related.setOrderId(request.getOrderId());
            entity.setOrder(related);
        }
        if (request.getTicketTypeId() != null) {
            com.yoevent.ticketing_service.entity.TicketType related = new com.yoevent.ticketing_service.entity.TicketType();
            related.setTicketId(request.getTicketTypeId());
            entity.setTicketType(related);
        }
        entity.setQuantity(request.getQuantity());
        entity.setUnitPrice(request.getUnitPrice());
        entity.setSubtotal(request.getSubtotal());
        return entity;
    }
}
