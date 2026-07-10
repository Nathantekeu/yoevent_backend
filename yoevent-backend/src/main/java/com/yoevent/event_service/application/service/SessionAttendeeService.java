package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.port.in.SessionAttendeeUseCase;
import com.yoevent.event_service.domain.port.out.SessionAttendeeRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.SessionAttendeeEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.SessionAttendeeRequest;
import com.yoevent.event_service.infrastructure.web.dto.SessionAttendeeResponse;
import com.yoevent.event_service.infrastructure.web.mapper.SessionAttendeeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SessionAttendeeService implements SessionAttendeeUseCase {

    private final SessionAttendeeRepositoryPort repository;

    @Override
    public List<SessionAttendeeResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> SessionAttendeeMapper.toDto(SessionAttendeeEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public SessionAttendeeResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> SessionAttendeeMapper.toDto(SessionAttendeeEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("SessionAttendee not found with id: " + id));
    }

    @Override
    public SessionAttendeeResponse save(SessionAttendeeRequest request) {
        var domain = SessionAttendeeEntityMapper.toDomain(SessionAttendeeMapper.toEntity(request));
        domain.setTenantId(UUID.fromString(TenantContext.getTenantId()));
        var saved = repository.save(domain);
        return SessionAttendeeMapper.toDto(SessionAttendeeEntityMapper.toEntity(saved));
    }

    @Override
    public SessionAttendeeResponse update(UUID id, SessionAttendeeRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SessionAttendee not found with id: " + id));
        var domain = SessionAttendeeEntityMapper.toDomain(SessionAttendeeMapper.toEntity(request));
        domain.setId(id);
        domain.setTenantId(existing.getTenantId());
        return SessionAttendeeMapper.toDto(SessionAttendeeEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("SessionAttendee not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
