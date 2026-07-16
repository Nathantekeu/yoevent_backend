package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.port.in.EventResourceUseCase;
import com.yoevent.event_service.domain.port.out.EventResourceRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.EventResourceEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.EventResourceRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventResourceResponse;
import com.yoevent.event_service.infrastructure.web.mapper.EventResourceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventResourceService implements EventResourceUseCase {

    private final EventResourceRepositoryPort repository;

    @Override
    public List<EventResourceResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> EventResourceMapper.toDto(EventResourceEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public List<EventResourceResponse> findByEventId(UUID eventId) {
        return repository.findByEventId(eventId).stream()
                .map(d -> EventResourceMapper.toDto(EventResourceEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public EventResourceResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> EventResourceMapper.toDto(EventResourceEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + id));
    }

    @Override
    public EventResourceResponse save(EventResourceRequest request) {
        if (request.getStatus() == null) {
            request.setStatus("AVAILABLE");
        }
        var domain = EventResourceEntityMapper.toDomain(EventResourceMapper.toEntity(request));
        domain.setTenantId(UUID.fromString(TenantContext.getTenantId()));
        
        int available = domain.getQuantityAvailable() != null ? domain.getQuantityAvailable() : (domain.getQuantity() != null ? domain.getQuantity() : 0);
        int reserved = domain.getQuantityReserved() != null ? domain.getQuantityReserved() : 0;
        domain.setQuantityAvailable(available);
        domain.setQuantityReserved(reserved);
        domain.setQuantityRemaining(available - reserved);
        domain.setQuantity(available);

        return EventResourceMapper.toDto(EventResourceEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public EventResourceResponse update(UUID id, EventResourceRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + id));
        var domain = EventResourceEntityMapper.toDomain(EventResourceMapper.toEntity(request));
        domain.setResourceId(id);
        domain.setTenantId(existing.getTenantId());

        int available = domain.getQuantityAvailable() != null ? domain.getQuantityAvailable() : (domain.getQuantity() != null ? domain.getQuantity() : 0);
        int reserved = domain.getQuantityReserved() != null ? domain.getQuantityReserved() : 0;
        domain.setQuantityAvailable(available);
        domain.setQuantityReserved(reserved);
        domain.setQuantityRemaining(available - reserved);
        domain.setQuantity(available);

        return EventResourceMapper.toDto(EventResourceEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Resource not found with id: " + id);
        }
        repository.deleteById(id);
    }

    @Override
    public List<EventResourceResponse> findByLocationId(UUID locationId) {
        return repository.findByLocationId(locationId).stream()
                .map(d -> EventResourceMapper.toDto(EventResourceEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }
}
