package com.yoevent.ticketing_service.application.service;

import com.yoevent.ticketing_service.domain.model.OrderItem;
import com.yoevent.ticketing_service.domain.model.TicketType;
import com.yoevent.ticketing_service.domain.port.in.OrderItemUseCase;
import com.yoevent.ticketing_service.domain.port.out.OrderItemRepositoryPort;
import com.yoevent.ticketing_service.domain.port.out.TicketTypeRepositoryPort;
import com.yoevent.common.tenant.TenantContext;
import com.yoevent.ticketing_service.infrastructure.exception.BadRequestException;
import com.yoevent.ticketing_service.infrastructure.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderItemService implements OrderItemUseCase {

    private final OrderItemRepositoryPort repository;
    private final TicketCapacityService ticketCapacityService;
    private final TicketTypeRepositoryPort ticketTypeRepository;

    @Override
    public List<OrderItem> findAll() {
        return repository.findAll();
    }

    @Override
    public OrderItem findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OrderItem not found with id: " + id));
    }

    @Override
    @Transactional
    public OrderItem save(OrderItem orderItem) {
        UUID ticketTypeId = orderItem.getTicketType() != null ? orderItem.getTicketType().getTicketId() : null;
        if (ticketTypeId == null) {
            throw new BadRequestException("Ticket type ID is required");
        }
        int qty = orderItem.getQuantity() != null ? orderItem.getQuantity() : 1;

        ticketCapacityService.reserveCapacity(ticketTypeId, qty);

        if (orderItem.getTenantId() == null) {
            String contextTenantId = TenantContext.getTenantId();
            if (contextTenantId != null && !contextTenantId.isBlank()) {
                orderItem.setTenantId(UUID.fromString(contextTenantId));
            }
        }

        try {
            TicketType ticketType = ticketTypeRepository.findById(ticketTypeId)
                    .orElseThrow(() -> new ResourceNotFoundException("TicketType not found with id: " + ticketTypeId));

            ticketType.setQuantitySold((ticketType.getQuantitySold() != null ? ticketType.getQuantitySold() : 0) + qty);
            ticketTypeRepository.save(ticketType);

            orderItem.setTicketType(ticketType);
            return repository.save(orderItem);
        } catch (Exception e) {
            ticketCapacityService.releaseCapacity(ticketTypeId, qty);
            throw e;
        }
    }

    @Override
    @Transactional
    public OrderItem update(UUID id, OrderItem orderItem) {
        OrderItem existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OrderItem not found with id: " + id));

        orderItem.setItemId(id);
        if (orderItem.getTicketType() == null) {
            orderItem.setTicketType(existing.getTicketType());
        }

        return repository.save(orderItem);
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        OrderItem existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OrderItem not found with id: " + id));

        TicketType ticketType = existing.getTicketType();
        int qty = existing.getQuantity() != null ? existing.getQuantity() : 0;
        if (ticketType != null && qty > 0) {
            TicketType loaded = ticketTypeRepository.findById(ticketType.getTicketId())
                    .orElseThrow(() -> new ResourceNotFoundException("TicketType not found"));
            int currentSold = loaded.getQuantitySold() != null ? loaded.getQuantitySold() : 0;
            loaded.setQuantitySold(Math.max(0, currentSold - qty));
            ticketTypeRepository.save(loaded);
            ticketCapacityService.releaseCapacity(loaded.getTicketId(), qty);
        }

        repository.deleteById(id);
    }
}
