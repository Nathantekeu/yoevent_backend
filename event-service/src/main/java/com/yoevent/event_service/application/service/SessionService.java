package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.application.security.EventAuthorization;
import com.yoevent.event_service.application.util.PageUtil;
import com.yoevent.event_service.domain.port.in.SessionUseCase;
import com.yoevent.event_service.domain.port.out.SessionRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.SessionEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.SessionRequest;
import com.yoevent.event_service.infrastructure.web.dto.SessionResponse;
import com.yoevent.event_service.infrastructure.web.mapper.SessionMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SessionService implements SessionUseCase {

    private final SessionRepositoryPort repository;

    @Override
    public List<SessionResponse> findAll() {
        populateMdc();
        return repository.findAll().stream()
                .map(d -> SessionMapper.toDto(SessionEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public Page<SessionResponse> findAll(Pageable pageable) {
        populateMdc();
        return PageUtil.paginate(findAll(), pageable);
    }

    @Override
    public SessionResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> SessionMapper.toDto(SessionEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("Session not found with id: " + id));
    }

    @Override
    public SessionResponse save(SessionRequest request) {
        populateMdc();
        var domain = SessionEntityMapper.toDomain(SessionMapper.toEntity(request));
        String tid = TenantContext.getTenantId();
        if (tid != null && !tid.isBlank()) domain.setTenantId(java.util.UUID.fromString(tid));
        if (!EventAuthorization.hasManagementRole()) {
            throw new com.yoevent.event_service.domain.exception.TenantIsolationException(
                    "Caller must hold TENANT_OWNER or ADMIN role to manage sessions");
        }
        var saved = repository.save(domain);
        return SessionMapper.toDto(SessionEntityMapper.toEntity(saved));
    }

    @Override
    public SessionResponse update(UUID id, SessionRequest request) {
        populateMdc();
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found with id: " + id));
        if (!EventAuthorization.hasManagementRole()) {
            throw new com.yoevent.event_service.domain.exception.TenantIsolationException(
                    "Caller must hold TENANT_OWNER or ADMIN role to manage sessions");
        }
        var domain = SessionEntityMapper.toDomain(SessionMapper.toEntity(request));
        domain.setSessionId(id);
        String tid = TenantContext.getTenantId();
        if (tid != null && !tid.isBlank()) domain.setTenantId(java.util.UUID.fromString(tid));
        return SessionMapper.toDto(SessionEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        populateMdc();
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Session not found with id: " + id);
        }
        repository.deleteById(id);
    }

    @Override
    public List<SessionResponse> findByLocationId(UUID locationId) {
        return repository.findByLocationId(locationId).stream()
                .map(d -> SessionMapper.toDto(SessionEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    private void populateMdc() {
        MDC.put("tenantId", TenantContext.getTenantId() != null ? TenantContext.getTenantId() : "system");
        MDC.put("userId", TenantContext.getUserId() != null ? TenantContext.getUserId() : "system");
    }
}
