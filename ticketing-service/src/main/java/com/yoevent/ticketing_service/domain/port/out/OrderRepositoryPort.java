package com.yoevent.ticketing_service.domain.port.out;

import com.yoevent.ticketing_service.domain.model.Order;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepositoryPort {

    Optional<Order> findById(UUID id);

    List<Order> findAll();

    Order save(Order order);

    void deleteById(UUID id);

    boolean existsById(UUID id);

    List<Order> findByUserId(UUID userId);

    List<Order> findByEventId(UUID eventId);

    List<Order> findByTenantId(UUID tenantId);

    BigDecimal sumPlatformFees();
}
