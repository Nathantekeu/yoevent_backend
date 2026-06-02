package com.yoevent.ticketing_service.application.service;

import com.yoevent.ticketing_service.infrastructure.web.dto.OrderRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.OrderResponse;
import com.yoevent.ticketing_service.infrastructure.persistence.entity.Order;
import com.yoevent.ticketing_service.infrastructure.web.mapper.OrderMapper;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.OrderRepository;
import com.yoevent.ticketing_service.infrastructure.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository order_repository;
    private final KafkaTemplate<String, Object> kafka_template;
    private final RestTemplate restTemplate;

    @Value("${services.auth.url}")
    private String authServiceUrl;

    private static final String TOPIC = "ticket-purchased";

    public List<OrderResponse> findAll() {
        return order_repository.findAll().stream()
                .map(OrderMapper::toDto)
                .collect(Collectors.toList());
    }

    public List<OrderResponse> findByUserId(UUID userId) {
        return order_repository.findByUserId(userId).stream()
                .map(OrderMapper::toDto)
                .collect(Collectors.toList());
    }

    public OrderResponse findById(UUID id) {
        Order entity = order_repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        return OrderMapper.toDto(entity);
    }

    public OrderResponse save(OrderRequest request, String planTier) {
        Order entity = OrderMapper.toEntity(request);
        entity.setPlatformFee(calculatePlatformFee(request.getTotalAmount(), planTier));
        Order saved_order = order_repository.save(entity);
        
        // Publish event to Kafka
        try {
            log.info("Publishing ticket-purchased event for Order ID: {}", saved_order.getOrderId());
            String payload = String.format("{\"eventId\":\"%s\", \"orderId\":\"%s\", \"totalAmount\":%s}", 
                    saved_order.getEventId(), saved_order.getOrderId(), saved_order.getTotalAmount());
            kafka_template.send(TOPIC, saved_order.getEventId().toString(), payload);
        } catch (Exception e) {
            log.error("Failed to publish Kafka event for Order ID: {}", saved_order.getOrderId(), e);
        }
        
        return OrderMapper.toDto(saved_order);
    }

    private BigDecimal calculatePlatformFee(BigDecimal totalAmount, String planTier) {
        if (totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        try {
            CommissionDto settings = restTemplate.getForObject(
                    authServiceUrl + "/api/v1/platforms/commission", CommissionDto.class);
            if (settings == null) return BigDecimal.ZERO;

            String tier = planTier != null ? planTier.toUpperCase() : "FREE";
            if ("PREMIUM".equals(tier)) {
                return settings.premiumCommissionFlatFee != null
                        ? settings.premiumCommissionFlatFee
                        : BigDecimal.ZERO;
            } else {
                if (settings.baseCommissionRate == null) return BigDecimal.ZERO;
                return totalAmount.multiply(settings.baseCommissionRate)
                        .divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
            }
        } catch (Exception e) {
            log.warn("Could not fetch commission settings, applying zero fee: {}", e.getMessage());
            return BigDecimal.ZERO;
        }
    }

    private static class CommissionDto {
        public BigDecimal baseCommissionRate;
        public BigDecimal premiumCommissionFlatFee;
    }

    public OrderResponse update(UUID id, OrderRequest request) {
        Order existing = order_repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        
        Order updated_entity = OrderMapper.toEntity(request);
        updated_entity.setOrderId(id);
        
        return OrderMapper.toDto(order_repository.save(updated_entity));
    }

    public void deleteById(UUID id) {
        if (!order_repository.existsById(id)) {
            throw new ResourceNotFoundException("Order not found with id: " + id);
        }
        order_repository.deleteById(id);
    }
}