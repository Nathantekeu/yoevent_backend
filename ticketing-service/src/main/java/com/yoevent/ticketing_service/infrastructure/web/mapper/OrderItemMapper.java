package com.yoevent.ticketing_service.infrastructure.web.mapper;

import com.yoevent.ticketing_service.domain.model.Order;
import com.yoevent.ticketing_service.domain.model.OrderItem;
import com.yoevent.ticketing_service.domain.model.TicketType;
import com.yoevent.ticketing_service.infrastructure.web.dto.OrderItemRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.OrderItemResponse;

public class OrderItemMapper {

    public static OrderItemResponse toResponse(OrderItem domain) {
        if (domain == null) return null;
        OrderItemResponse dto = new OrderItemResponse();
        dto.setItemId(domain.getItemId());
        dto.setOrderId(domain.getOrder() != null ? domain.getOrder().getOrderId() : null);
        dto.setTicketTypeId(domain.getTicketType() != null ? domain.getTicketType().getTicketId() : null);
        dto.setQuantity(domain.getQuantity());
        dto.setUnitPrice(domain.getUnitPrice());
        dto.setSubtotal(domain.getSubtotal());
        return dto;
    }

    public static OrderItem toDomain(OrderItemRequest request) {
        if (request == null) return null;
        Order order = null;
        if (request.getOrderId() != null) {
            order = Order.builder().orderId(request.getOrderId()).build();
        }
        TicketType ticketType = null;
        if (request.getTicketTypeId() != null) {
            ticketType = TicketType.builder().ticketId(request.getTicketTypeId()).build();
        }
        return OrderItem.builder()
                .order(order)
                .ticketType(ticketType)
                .quantity(request.getQuantity())
                .unitPrice(request.getUnitPrice())
                .subtotal(request.getSubtotal())
                .build();
    }
}
