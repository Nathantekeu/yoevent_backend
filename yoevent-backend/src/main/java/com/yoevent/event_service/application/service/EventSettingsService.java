package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.port.in.EventSettingsUseCase;
import com.yoevent.event_service.domain.port.out.EventSettingsRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.EventSettingsEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.EventSettingsRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventSettingsResponse;
import com.yoevent.event_service.infrastructure.web.mapper.EventSettingsMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventSettingsService implements EventSettingsUseCase {

    private final EventSettingsRepositoryPort repository;

    @Override
    public List<EventSettingsResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> EventSettingsMapper.toDto(EventSettingsEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public EventSettingsResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> EventSettingsMapper.toDto(EventSettingsEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("EventSettings not found with id: " + id));
    }

    @Override
    public EventSettingsResponse findByEventId(UUID eventId) {
        return repository.findByEventId(eventId)
                .map(d -> EventSettingsMapper.toDto(EventSettingsEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("EventSettings not found for event id: " + eventId));
    }

    @Override
    public EventSettingsResponse save(EventSettingsRequest request) {
        var domain = EventSettingsEntityMapper.toDomain(EventSettingsMapper.toEntity(request));
        domain.setTenantId(UUID.fromString(TenantContext.getTenantId()));
        var saved = repository.save(domain);
        return EventSettingsMapper.toDto(EventSettingsEntityMapper.toEntity(saved));
    }

    @Override
    public EventSettingsResponse update(UUID id, EventSettingsRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventSettings not found with id: " + id));
        var domain = EventSettingsEntityMapper.toDomain(EventSettingsMapper.toEntity(request));
        domain.setSettingId(id);
        domain.setTenantId(existing.getTenantId());
        return EventSettingsMapper.toDto(EventSettingsEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("EventSettings not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
