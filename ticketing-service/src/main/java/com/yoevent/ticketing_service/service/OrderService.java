package com.yoevent.ticketing_service.service;

import com.yoevent.ticketing_service.dto.OrderRequest;
import com.yoevent.ticketing_service.dto.OrderResponse;
import com.yoevent.ticketing_service.entity.Order;
import com.yoevent.ticketing_service.mapper.OrderMapper;
import com.yoevent.ticketing_service.repository.OrderRepository;
import com.yoevent.ticketing_service.exception.ResourceNotFoundException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    private static final String TOPIC = "ticket-purchased";

    public List<OrderResponse> findAll() {
        return orderRepository.findAll().stream()
                .map(OrderMapper::toDto)
                .collect(Collectors.toList());
    }

    public List<OrderResponse> findByUserId(UUID userId) {
        return orderRepository.findByUserId(userId).stream()
                .map(OrderMapper::toDto)
                .collect(Collectors.toList());
    }

    public OrderResponse findById(UUID id) {
        Order entity = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        return OrderMapper.toDto(entity);
    }

    public OrderResponse save(OrderRequest request) {
        Order entity = OrderMapper.toEntity(request);
        Order savedOrder = orderRepository.save(entity);
        
        // Publish event to Kafka
        try {
            log.info("Publishing ticket-purchased event for Order ID: {}", savedOrder.getOrderId());
            String payload = String.format("{\"eventId\":\"%s\", \"orderId\":\"%s\", \"totalAmount\":%s}", 
                    savedOrder.getEventId(), savedOrder.getOrderId(), savedOrder.getTotalAmount());
            kafkaTemplate.send(TOPIC, savedOrder.getEventId().toString(), payload);
        } catch (Exception e) {
            log.error("Failed to publish Kafka event for Order ID: {}", savedOrder.getOrderId(), e);
        }
        
        return OrderMapper.toDto(savedOrder);
    }

    public OrderResponse update(UUID id, OrderRequest request) {
        Order existing = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        
        Order updatedEntity = OrderMapper.toEntity(request);
        updatedEntity.setOrderId(id);
        
        return OrderMapper.toDto(orderRepository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!orderRepository.existsById(id)) {
            throw new ResourceNotFoundException("Order not found with id: " + id);
        }
        orderRepository.deleteById(id);
    }
}
