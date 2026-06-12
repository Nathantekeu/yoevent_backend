package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.port.in.EventScheduleUseCase;
import com.yoevent.event_service.domain.port.out.EventScheduleRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.EventScheduleEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.EventScheduleRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventScheduleResponse;
import com.yoevent.event_service.infrastructure.web.mapper.EventScheduleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventScheduleService implements EventScheduleUseCase {

    private final EventScheduleRepositoryPort repository;

    @Override
    public List<EventScheduleResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> EventScheduleMapper.toDto(EventScheduleEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public EventScheduleResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> EventScheduleMapper.toDto(EventScheduleEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("EventSchedule not found with id: " + id));
    }

    @Override
    public EventScheduleResponse save(EventScheduleRequest request) {
        var domain = EventScheduleEntityMapper.toDomain(EventScheduleMapper.toEntity(request));
        String tid = TenantContext.getTenantId();
        if (tid != null && !tid.isBlank()) domain.setTenantId(java.util.UUID.fromString(tid));
        var saved = repository.save(domain);
        return EventScheduleMapper.toDto(EventScheduleEntityMapper.toEntity(saved));
    }

    @Override
    public EventScheduleResponse update(UUID id, EventScheduleRequest request) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventSchedule not found with id: " + id));
        var domain = EventScheduleEntityMapper.toDomain(EventScheduleMapper.toEntity(request));
        domain.setScheduleId(id);
        String tid = TenantContext.getTenantId();
        if (tid != null && !tid.isBlank()) domain.setTenantId(java.util.UUID.fromString(tid));
        return EventScheduleMapper.toDto(EventScheduleEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("EventSchedule not found with id: " + id);
        }
        repository.deleteById(id);
    }

    @Override
    public List<EventScheduleResponse> findByLocationId(UUID locationId) {
        return repository.findByLocationId(locationId).stream()
                .map(d -> EventScheduleMapper.toDto(EventScheduleEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }
}
