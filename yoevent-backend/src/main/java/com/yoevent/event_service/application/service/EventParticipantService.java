package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.port.in.EventParticipantUseCase;
import com.yoevent.event_service.domain.port.out.EventParticipantRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.EventParticipantEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.EventParticipantRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventParticipantResponse;
import com.yoevent.event_service.infrastructure.web.mapper.EventParticipantMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service("eventParticipantService")
@RequiredArgsConstructor
public class EventParticipantService implements EventParticipantUseCase {

    private final EventParticipantRepositoryPort repository;

    @Override
    public List<EventParticipantResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> EventParticipantMapper.toDto(EventParticipantEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public List<EventParticipantResponse> findByEventId(UUID eventId) {
        return repository.findByEventId(eventId).stream()
                .map(d -> EventParticipantMapper.toDto(EventParticipantEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public List<EventParticipantResponse> findByEventIdAndRoleName(UUID eventId, String roleName) {
        return repository.findByEventIdAndRoleName(eventId, roleName).stream()
                .map(d -> EventParticipantMapper.toDto(EventParticipantEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public EventParticipantResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> EventParticipantMapper.toDto(EventParticipantEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("Participant not found with id: " + id));
    }

    @Override
    public EventParticipantResponse save(EventParticipantRequest request) {
        var existing = repository.findByEventIdAndPersonIdAndRoleId(request.getEventId(), request.getPersonId(), request.getRoleId());
        if (existing.isPresent()) {
            return EventParticipantMapper.toDto(EventParticipantEntityMapper.toEntity(existing.get()));
        }
        var domain = EventParticipantEntityMapper.toDomain(EventParticipantMapper.toEntity(request));
        domain.setTenantId(UUID.fromString(TenantContext.getTenantId()));
        if (domain.getStatus() == null) {
            domain.setStatus("invited");
        }
        return EventParticipantMapper.toDto(EventParticipantEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public EventParticipantResponse update(UUID id, EventParticipantRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Participant not found with id: " + id));
        var domain = EventParticipantEntityMapper.toDomain(EventParticipantMapper.toEntity(request));
        domain.setId(id);
        domain.setTenantId(existing.getTenantId());
        return EventParticipantMapper.toDto(EventParticipantEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Participant not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
