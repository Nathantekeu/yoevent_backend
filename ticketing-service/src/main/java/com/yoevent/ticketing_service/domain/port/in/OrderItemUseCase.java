package com.yoevent.ticketing_service.domain.port.in;

import com.yoevent.ticketing_service.domain.model.OrderItem;

import java.util.List;
import java.util.UUID;

public interface OrderItemUseCase {

    List<OrderItem> findAll();

    OrderItem findById(UUID id);

    OrderItem save(OrderItem orderItem);

    OrderItem update(UUID id, OrderItem orderItem);

    void deleteById(UUID id);
}
