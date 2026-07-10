package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.common.tenant.TenantGuard;
import com.yoevent.event_service.domain.port.in.EventSectionUseCase;
import com.yoevent.event_service.domain.port.out.EventSectionRepositoryPort;
import com.yoevent.event_service.application.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.EventSectionEntityMapper;
import com.yoevent.event_service.application.dto.EventSectionRequest;
import com.yoevent.event_service.application.dto.EventSectionResponse;
import com.yoevent.event_service.infrastructure.web.mapper.EventSectionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventSectionService implements EventSectionUseCase {

    private final EventSectionRepositoryPort repository;

    @Override
    public List<EventSectionResponse> findAll() {
        return repository.findAll().stream()
                .map(section -> EventSectionMapper.toDto(EventSectionEntityMapper.toEntity(section)))
                .collect(Collectors.toList());
    }

    @Override
    public List<EventSectionResponse> findByEventId(UUID eventId) {
        return repository.findByEventId(eventId).stream()
                .map(section -> EventSectionMapper.toDto(EventSectionEntityMapper.toEntity(section)))
                .collect(Collectors.toList());
    }

    @Override
    public EventSectionResponse findById(UUID id) {
        return repository.findById(id)
                .map(section -> EventSectionMapper.toDto(EventSectionEntityMapper.toEntity(section)))
                .orElseThrow(() -> new ResourceNotFoundException("EventSection not found with id: " + id));
    }

    @Override
    @Transactional
    public EventSectionResponse save(EventSectionRequest request) {
        var domain = EventSectionEntityMapper.toDomain(EventSectionMapper.toEntity(request));
        applyTenantId(domain);
        var saved = repository.save(domain);
        return EventSectionMapper.toDto(EventSectionEntityMapper.toEntity(saved));
    }

    @Override
    @Transactional
    public EventSectionResponse update(UUID id, EventSectionRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventSection not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());

        var domain = EventSectionEntityMapper.toDomain(EventSectionMapper.toEntity(request));
        domain.setSectionId(id);
        applyTenantId(domain);
        var saved = repository.save(domain);
        return EventSectionMapper.toDto(EventSectionEntityMapper.toEntity(saved));
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventSection not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        repository.deleteById(id);
    }

    private void applyTenantId(com.yoevent.event_service.domain.model.EventSection domain) {
        String contextTenantId = TenantContext.getTenantId();
        if (contextTenantId != null && !contextTenantId.isBlank()) {
            domain.setTenantId(UUID.fromString(contextTenantId));
        }
    }
}
