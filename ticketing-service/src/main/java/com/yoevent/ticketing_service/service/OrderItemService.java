package com.yoevent.ticketing_service.service;

import com.yoevent.ticketing_service.dto.OrderItemRequest;
import com.yoevent.ticketing_service.dto.OrderItemResponse;
import com.yoevent.ticketing_service.entity.OrderItem;
import com.yoevent.ticketing_service.mapper.OrderItemMapper;
import com.yoevent.ticketing_service.repository.OrderItemRepository;
import com.yoevent.ticketing_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderItemService {

    private final OrderItemRepository repository;

    public List<OrderItemResponse> findAll() {
        return repository.findAll().stream()
                .map(OrderItemMapper::toDto)
                .collect(Collectors.toList());
    }

    public OrderItemResponse findById(UUID id) {
        OrderItem entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OrderItem not found with id: " + id));
        return OrderItemMapper.toDto(entity);
    }

    public OrderItemResponse save(OrderItemRequest request) {
        OrderItem entity = OrderItemMapper.toEntity(request);
        OrderItem savedEntity = repository.save(entity);
        return OrderItemMapper.toDto(savedEntity);
    }

    public OrderItemResponse update(UUID id, OrderItemRequest request) {
        OrderItem existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OrderItem not found with id: " + id));
        
        OrderItem updatedEntity = OrderItemMapper.toEntity(request);
        updatedEntity.setItemId(id);
        // keep old created_at etc.
        
        return OrderItemMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("OrderItem not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
