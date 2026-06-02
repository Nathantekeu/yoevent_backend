package com.yoevent.ticketing_service.domain.port.in;

import com.yoevent.ticketing_service.infrastructure.web.dto.OrderRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.OrderResponse;
import com.yoevent.ticketing_service.infrastructure.persistence.entity.Order;
import com.yoevent.ticketing_service.infrastructure.web.mapper.OrderMapper;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.OrderRepository;
import com.yoevent.ticketing_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): OrderUseCase.
 * Implemented by the application service OrderService.
 */
public interface OrderUseCase {

    List<OrderResponse> findAll();
    List<OrderResponse> findByUserId(UUID userId);
    OrderResponse findById(UUID id);
    OrderResponse save(OrderRequest request);
    OrderResponse update(UUID id, OrderRequest request);
    void deleteById(UUID id);
}
