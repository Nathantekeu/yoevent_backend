package com.yoevent.ticketing_service.application.service;

import com.yoevent.ticketing_service.infrastructure.web.dto.OrderItemRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.OrderItemResponse;
import com.yoevent.ticketing_service.infrastructure.persistence.entity.OrderItem;
import com.yoevent.ticketing_service.infrastructure.persistence.entity.TicketType;
import com.yoevent.ticketing_service.infrastructure.web.mapper.OrderItemMapper;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.OrderItemRepository;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.TicketTypeRepository;
import com.yoevent.ticketing_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.ticketing_service.infrastructure.exception.BadRequestException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service managing order items with Redis capacity checks.
 *
 * @author Thomas Djotio Ndié
 * @since 2026-05-27
 */
@Service
@RequiredArgsConstructor
public class OrderItemService {

    private final OrderItemRepository repository;
    private final TicketCapacityService ticketCapacityService;
    private final TicketTypeRepository ticketTypeRepository;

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

    @Transactional
    public OrderItemResponse save(OrderItemRequest request) {
        UUID ticketTypeId = request.getTicketTypeId();
        if (ticketTypeId == null) {
            throw new BadRequestException("Ticket type ID is required");
        }
        int qty = request.getQuantity() != null ? request.getQuantity() : 1;

        // Reserve capacity in Redis
        ticketCapacityService.reserveCapacity(ticketTypeId, qty);

        try {
            TicketType ticketType = ticketTypeRepository.findById(ticketTypeId)
                    .orElseThrow(() -> new ResourceNotFoundException("TicketType not found with id: " + ticketTypeId));

            ticketType.setQuantitySold((ticketType.getQuantitySold() != null ? ticketType.getQuantitySold() : 0) + qty);
            ticketTypeRepository.save(ticketType);

            OrderItem entity = OrderItemMapper.toEntity(request);
            entity.setTicketType(ticketType);
            OrderItem saved_entity = repository.save(entity);
            return OrderItemMapper.toDto(saved_entity);
        } catch (Exception e) {
            // Roll back Redis capacity
            ticketCapacityService.releaseCapacity(ticketTypeId, qty);
            throw e;
        }
    }

    @Transactional
    public OrderItemResponse update(UUID id, OrderItemRequest request) {
        OrderItem existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OrderItem not found with id: " + id));
        
        OrderItem updated_entity = OrderItemMapper.toEntity(request);
        updated_entity.setItemId(id);
        
        if (updated_entity.getTicketType() == null) {
            updated_entity.setTicketType(existing.getTicketType());
        }
        
        return OrderItemMapper.toDto(repository.save(updated_entity));
    }

    @Transactional
    public void deleteById(UUID id) {
        OrderItem existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OrderItem not found with id: " + id));

        TicketType ticketType = existing.getTicketType();
        int qty = existing.getQuantity() != null ? existing.getQuantity() : 0;
        if (ticketType != null && qty > 0) {
            int currentSold = ticketType.getQuantitySold() != null ? ticketType.getQuantitySold() : 0;
            ticketType.setQuantitySold(Math.max(0, currentSold - qty));
            ticketTypeRepository.save(ticketType);

            // Release capacity back to Redis
            ticketCapacityService.releaseCapacity(ticketType.getTicketId(), qty);
        }

        repository.deleteById(id);
    }
}