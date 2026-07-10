package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantGuard;
import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.port.in.SessionSpeakerUseCase;
import com.yoevent.event_service.domain.port.out.SessionSpeakerRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.SessionSpeakerEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.SessionSpeakerRequest;
import com.yoevent.event_service.infrastructure.web.dto.SessionSpeakerResponse;
import com.yoevent.event_service.infrastructure.web.mapper.SessionSpeakerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SessionSpeakerService implements SessionSpeakerUseCase {

    private final SessionSpeakerRepositoryPort repository;

    @Override
    public List<SessionSpeakerResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> SessionSpeakerMapper.toDto(SessionSpeakerEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public SessionSpeakerResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> SessionSpeakerMapper.toDto(SessionSpeakerEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("SessionSpeaker not found with id: " + id));
    }

    @Override
    public SessionSpeakerResponse save(SessionSpeakerRequest request) {
        var domain = SessionSpeakerEntityMapper.toDomain(SessionSpeakerMapper.toEntity(request));
        String tid = TenantContext.getTenantId();
        if (tid != null && !tid.isBlank()) {
            domain.setTenantId(java.util.UUID.fromString(tid));
        }
        var saved = repository.save(domain);
        return SessionSpeakerMapper.toDto(SessionSpeakerEntityMapper.toEntity(saved));
    }

    @Override
    public SessionSpeakerResponse update(UUID id, SessionSpeakerRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SessionSpeaker not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        
        var domain = SessionSpeakerEntityMapper.toDomain(SessionSpeakerMapper.toEntity(request));
        domain.setId(id);
        String tid = TenantContext.getTenantId();
        if (tid != null && !tid.isBlank()) {
            domain.setTenantId(java.util.UUID.fromString(tid));
        }
        return SessionSpeakerMapper.toDto(SessionSpeakerEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SessionSpeaker not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        repository.deleteById(id);
    }
}
