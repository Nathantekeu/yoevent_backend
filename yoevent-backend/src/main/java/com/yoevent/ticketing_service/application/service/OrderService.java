package com.yoevent.ticketing_service.application.service;

import com.yoevent.events.TicketPurchasedEvent;
import com.yoevent.ticketing_service.domain.model.Order;
import com.yoevent.ticketing_service.domain.port.in.OrderUseCase;
import com.yoevent.ticketing_service.domain.port.out.AuthServicePort;
import com.yoevent.ticketing_service.domain.port.out.EventPublisherPort;
import com.yoevent.ticketing_service.domain.port.out.OrderRepositoryPort;
import com.yoevent.common.tenant.TenantContext;
import com.yoevent.ticketing_service.infrastructure.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService implements OrderUseCase {

    private final OrderRepositoryPort repository;
    private final EventPublisherPort eventPublisher;
    private final AuthServicePort authServicePort;

    @Override
    public List<Order> findAll() {
        return repository.findAll();
    }

    @Override
    public List<Order> findByUserId(UUID userId) {
        return repository.findByUserId(userId);
    }

    @Override
    public List<Order> findByTenantId(UUID tenantId) {
        return repository.findByTenantId(tenantId);
    }

    @Override
    public Order findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }

    @Override
    public Order save(Order order, String planTier) {
        if (order.getTenantId() == null) {
            String contextTenantId = TenantContext.getTenantId();
            if (contextTenantId != null && !contextTenantId.isBlank()) {
                order.setTenantId(UUID.fromString(contextTenantId));
            }
        }
        order.setPlatformFee(calculatePlatformFee(order.getTotalAmount(), planTier));
        Order saved = repository.save(order);

        eventPublisher.publishTicketPurchased(TicketPurchasedEvent.builder()
                .eventId(saved.getEventId() != null ? saved.getEventId().toString() : null)
                .orderId(saved.getOrderId() != null ? saved.getOrderId().toString() : null)
                .totalAmount(saved.getTotalAmount())
                .build());

        return saved;
    }

    @Override
    public Order update(UUID id, Order order) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        order.setOrderId(id);
        return repository.save(order);
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Order not found with id: " + id);
        }
        repository.deleteById(id);
    }

    @Override
    public BigDecimal sumPlatformFees() {
        return repository.sumPlatformFees();
    }

    private BigDecimal calculatePlatformFee(BigDecimal totalAmount, String planTier) {
        if (totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        AuthServicePort.CommissionSettings settings = authServicePort.getCommissionSettings();
        String tier = planTier != null ? planTier.toUpperCase() : "FREE";
        if ("PREMIUM".equals(tier)) {
            return settings.premiumCommissionFlatFee() != null
                    ? settings.premiumCommissionFlatFee()
                    : BigDecimal.ZERO;
        }
        BigDecimal rate = settings.baseCommissionRate();
        if ("FREE".equals(tier)) {
            rate = new BigDecimal("20.00");
        }
        if (rate == null) {
            return BigDecimal.ZERO;
        }
        return totalAmount.multiply(rate)
                .divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
    }
}
