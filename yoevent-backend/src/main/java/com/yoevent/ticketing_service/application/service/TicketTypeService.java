package com.yoevent.ticketing_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.ticketing_service.domain.model.TicketType;
import com.yoevent.ticketing_service.domain.port.in.TicketTypeUseCase;
import com.yoevent.ticketing_service.domain.port.out.TicketTypeRepositoryPort;
import com.yoevent.ticketing_service.infrastructure.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketTypeService implements TicketTypeUseCase {

    private final TicketTypeRepositoryPort repository;
    private final TicketCapacityService ticketCapacityService;

    @Override
    public List<TicketType> findAll() {
        return repository.findAll();
    }

    @Override
    public List<TicketType> findByEventId(UUID eventId) {
        return repository.findByEventId(eventId);
    }

    @Override
    public TicketType findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TicketType not found with id: " + id));
    }

    @Override
    @Transactional
    public TicketType save(TicketType ticketType) {
        applyTenantContext(ticketType);
        TicketType saved = repository.save(ticketType);
        ticketCapacityService.invalidateCache(saved.getTicketId());
        return saved;
    }

    @Override
    @Transactional
    public TicketType update(UUID id, TicketType ticketType) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TicketType not found with id: " + id));
        ticketType.setTicketId(id);
        applyTenantContext(ticketType);
        TicketType saved = repository.save(ticketType);
        ticketCapacityService.invalidateCache(id);
        return saved;
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("TicketType not found with id: " + id);
        }
        repository.deleteById(id);
        ticketCapacityService.invalidateCache(id);
    }

    @Override
    public List<TicketType> findByLocationId(UUID locationId) {
        return repository.findByLocationId(locationId);
    }

    private void applyTenantContext(TicketType ticketType) {
        if (ticketType.getTenantId() == null) {
            String contextTenantId = TenantContext.getTenantId();
            if (contextTenantId != null && !contextTenantId.isBlank()) {
                ticketType.setTenantId(UUID.fromString(contextTenantId));
            }
        }
    }
}
