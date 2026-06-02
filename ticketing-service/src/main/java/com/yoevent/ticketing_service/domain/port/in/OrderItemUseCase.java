package com.yoevent.ticketing_service.domain.port.in;

import com.yoevent.ticketing_service.infrastructure.web.dto.OrderItemRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.OrderItemResponse;
import com.yoevent.ticketing_service.infrastructure.persistence.entity.OrderItem;
import com.yoevent.ticketing_service.infrastructure.web.mapper.OrderItemMapper;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.OrderItemRepository;
import com.yoevent.ticketing_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): OrderItemUseCase.
 * Implemented by the application service OrderItemService.
 */
public interface OrderItemUseCase {

    List<OrderItemResponse> findAll();
    OrderItemResponse findById(UUID id);
    OrderItemResponse save(OrderItemRequest request);
    OrderItemResponse update(UUID id, OrderItemRequest request);
    void deleteById(UUID id);
}
