package com.yoevent.ticketing_service.domain.port.out;

import com.yoevent.ticketing_service.domain.model.OrderItem;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for OrderItem persistence.
 * Implemented by the infrastructure adapter (OrderItemRepositoryAdapter).
 */
public interface OrderItemRepositoryPort {

    Optional<OrderItem> findById(UUID id);

    List<OrderItem> findAll();

    OrderItem save(OrderItem entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
