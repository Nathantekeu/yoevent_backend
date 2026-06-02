package com.yoevent.ticketing_service.domain.port.out;

import com.yoevent.ticketing_service.domain.model.Order;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for Order persistence.
 * Implemented by the infrastructure adapter (OrderRepositoryAdapter).
 */
public interface OrderRepositoryPort {

    Optional<Order> findById(UUID id);

    List<Order> findAll();

    Order save(Order entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);

    List<Order> findByUserId(UUID userId);
}
