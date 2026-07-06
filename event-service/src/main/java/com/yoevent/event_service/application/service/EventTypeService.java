package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.port.in.EventTypeUseCase;
import com.yoevent.event_service.domain.port.out.EventTypeRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.EventTypeEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.EventTypeRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventTypeResponse;
import com.yoevent.event_service.infrastructure.web.mapper.EventTypeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventTypeService implements EventTypeUseCase {

    private final EventTypeRepositoryPort repository;

    @Override
    public List<EventTypeResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> EventTypeMapper.toDto(EventTypeEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public EventTypeResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> EventTypeMapper.toDto(EventTypeEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("EventType not found with id: " + id));
    }

    @Override
    public EventTypeResponse save(EventTypeRequest request) {
        var domain = EventTypeEntityMapper.toDomain(EventTypeMapper.toEntity(request));
        String tid = TenantContext.getTenantId();
        if (tid != null && !tid.isBlank()) {
            domain.setTenantId(UUID.fromString(tid));
        }
        var saved = repository.save(domain);
        return EventTypeMapper.toDto(EventTypeEntityMapper.toEntity(saved));
    }

    @Override
    public EventTypeResponse update(UUID id, EventTypeRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventType not found with id: " + id));
        var domain = EventTypeEntityMapper.toDomain(EventTypeMapper.toEntity(request));
        domain.setTypeId(id);
        domain.setTenantId(existing.getTenantId());
        return EventTypeMapper.toDto(EventTypeEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("EventType not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
