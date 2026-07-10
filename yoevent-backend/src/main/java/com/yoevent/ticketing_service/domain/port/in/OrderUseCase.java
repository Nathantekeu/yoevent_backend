package com.yoevent.ticketing_service.domain.port.in;

import com.yoevent.ticketing_service.domain.model.Order;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface OrderUseCase {

    List<Order> findAll();

    List<Order> findByUserId(UUID userId);

    List<Order> findByTenantId(UUID tenantId);

    Order findById(UUID id);

    Order save(Order order, String planTier);

    Order update(UUID id, Order order);

    void deleteById(UUID id);

    BigDecimal sumPlatformFees();
}
