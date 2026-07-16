package com.yoevent.ticketing_service.infrastructure.persistence.adapter;

import com.yoevent.ticketing_service.domain.model.Order;
import com.yoevent.ticketing_service.domain.model.OrderItem;
import com.yoevent.ticketing_service.domain.model.TicketType;
import com.yoevent.ticketing_service.domain.port.out.OrderItemRepositoryPort;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.OrderItemRepository;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaOrderItemRepositoryAdapter implements OrderItemRepositoryPort {

    private final OrderItemRepository repository;
    private final OrderRepository orderRepository;

    @Override
    public Optional<OrderItem> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<OrderItem> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public OrderItem save(OrderItem orderItem) {
        return toDomain(repository.save(toEntity(orderItem)));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    private OrderItem toDomain(com.yoevent.ticketing_service.infrastructure.persistence.entity.OrderItem e) {
        Order order = null;
        if (e.getOrder() != null) {
            order = Order.builder().orderId(e.getOrder().getOrderId()).build();
        }
        TicketType ticketType = null;
        if (e.getTicketType() != null) {
            ticketType = TicketType.builder()
                    .ticketId(e.getTicketType().getTicketId())
                    .locationId(e.getTicketType().getLocationId())
                    .build();
        }
        return OrderItem.builder()
                .itemId(e.getItemId())
                .tenantId(e.getTenantId())
                .order(order)
                .ticketType(ticketType)
                .quantity(e.getQuantity())
                .unitPrice(e.getUnitPrice())
                .subtotal(e.getSubtotal())
                .build();
    }

    private com.yoevent.ticketing_service.infrastructure.persistence.entity.OrderItem toEntity(OrderItem d) {
        com.yoevent.ticketing_service.infrastructure.persistence.entity.Order order = null;
        if (d.getOrder() != null && d.getOrder().getOrderId() != null) {
            order = orderRepository.findById(d.getOrder().getOrderId()).orElse(null);
        }
        com.yoevent.ticketing_service.infrastructure.persistence.entity.TicketType ticketType = null;
        if (d.getTicketType() != null && d.getTicketType().getTicketId() != null) {
            ticketType = new com.yoevent.ticketing_service.infrastructure.persistence.entity.TicketType();
            ticketType.setTicketId(d.getTicketType().getTicketId());
        }
        return com.yoevent.ticketing_service.infrastructure.persistence.entity.OrderItem.builder()
                .itemId(d.getItemId())
                .tenantId(d.getTenantId())
                .order(order)
                .ticketType(ticketType)
                .quantity(d.getQuantity())
                .unitPrice(d.getUnitPrice())
                .subtotal(d.getSubtotal())
                .build();
    }
}
