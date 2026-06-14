package com.yoevent.ticketing_service.infrastructure.persistence.adapter;

import com.yoevent.ticketing_service.domain.model.Order;
import com.yoevent.ticketing_service.domain.port.out.OrderRepositoryPort;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaOrderRepositoryAdapter implements OrderRepositoryPort {

    private final OrderRepository repository;

    @Override
    public Optional<Order> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Order> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public Order save(Order order) {
        return toDomain(repository.save(toEntity(order)));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    @Override
    public List<Order> findByUserId(UUID userId) {
        return repository.findByUserId(userId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Order> findByEventId(UUID eventId) {
        return repository.findByEventId(eventId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Order> findByTenantId(UUID tenantId) {
        return repository.findByTenantId(tenantId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public BigDecimal sumPlatformFees() {
        BigDecimal total = repository.sumPlatformFees();
        return total != null ? total : BigDecimal.ZERO;
    }

    private Order toDomain(com.yoevent.ticketing_service.infrastructure.persistence.entity.Order e) {
        return Order.builder()
                .orderId(e.getOrderId())
                .tenantId(e.getTenantId())
                .userId(e.getUserId())
                .eventId(e.getEventId())
                .totalAmount(e.getTotalAmount())
                .discountAmount(e.getDiscountAmount())
                .platformFee(e.getPlatformFee())
                .status(e.getStatus())
                .createdAt(e.getCreatedAt())
                .build();
    }

    private com.yoevent.ticketing_service.infrastructure.persistence.entity.Order toEntity(Order d) {
        return com.yoevent.ticketing_service.infrastructure.persistence.entity.Order.builder()
                .orderId(d.getOrderId())
                .tenantId(d.getTenantId())
                .userId(d.getUserId())
                .eventId(d.getEventId())
                .totalAmount(d.getTotalAmount())
                .discountAmount(d.getDiscountAmount())
                .platformFee(d.getPlatformFee())
                .status(d.getStatus())
                .createdAt(d.getCreatedAt())
                .build();
    }
}
