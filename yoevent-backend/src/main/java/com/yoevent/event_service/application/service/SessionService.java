package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantGuard;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.port.in.SessionUseCase;
import com.yoevent.event_service.domain.port.out.SessionRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.SessionEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.SessionRequest;
import com.yoevent.event_service.infrastructure.web.dto.SessionResponse;
import com.yoevent.event_service.infrastructure.web.mapper.SessionMapper;
import lombok.RequiredArgsConstructor;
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
        return repository.findAll().stream()
                .map(d -> SessionMapper.toDto(SessionEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public Page<SessionResponse> findAll(Pageable pageable) {
        return com.yoevent.event_service.application.util.PageUtil.paginate(findAll(), pageable);
    }

    @Override
    public SessionResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> SessionMapper.toDto(SessionEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("Session not found with id: " + id));
    }

    @Override
    public SessionResponse save(SessionRequest request) {
        var domain = SessionEntityMapper.toDomain(SessionMapper.toEntity(request));
        String tid = TenantContext.getTenantId();
        if (tid != null && !tid.isBlank()) domain.setTenantId(java.util.UUID.fromString(tid));
        validateTrackSessionNoOverlap(domain);
        var saved = repository.save(domain);
        return SessionMapper.toDto(SessionEntityMapper.toEntity(saved));
    }

    @Override
    public SessionResponse update(UUID id, SessionRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        var domain = SessionEntityMapper.toDomain(SessionMapper.toEntity(request));
        domain.setSessionId(id);
        String tid = TenantContext.getTenantId();
        if (tid != null && !tid.isBlank()) domain.setTenantId(java.util.UUID.fromString(tid));
        validateTrackSessionNoOverlap(domain);
        return SessionMapper.toDto(SessionEntityMapper.toEntity(repository.save(domain)));
    }

    private void validateTrackSessionNoOverlap(com.yoevent.event_service.domain.model.Session session) {
        if (session.getTrack() != null && session.getTrack().getTrackId() != null) {
            UUID trackId = session.getTrack().getTrackId();
            List<com.yoevent.event_service.domain.model.Session> trackSessions = repository.findByTrackId(trackId);
            java.time.LocalDateTime start = session.getStartTime();
            java.time.LocalDateTime end = session.getEndTime();
            if (start != null && end != null) {
                if (end.isBefore(start) || end.isEqual(start)) {
                    throw new com.yoevent.event_service.infrastructure.exception.BadRequestException("Session end time must be after start time");
                }
                for (com.yoevent.event_service.domain.model.Session s : trackSessions) {
                    if (s.getSessionId() != null && s.getSessionId().equals(session.getSessionId())) {
                        continue;
                    }
                    java.time.LocalDateTime sStart = s.getStartTime();
                    java.time.LocalDateTime sEnd = s.getEndTime();
                    if (sStart != null && sEnd != null) {
                        if (start.isBefore(sEnd) && sStart.isBefore(end)) {
                            throw new com.yoevent.event_service.infrastructure.exception.BadRequestException(
                                "Session overlaps with an existing session in the same track: " 
                                + s.getTitle() + " (" + sStart + " to " + sEnd + ")"
                            );
                        }
                    }
                }
            }
        }
    }

    @Override
    public void deleteById(UUID id) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        repository.deleteById(id);
    }

    @Override
    public List<SessionResponse> findByLocationId(UUID locationId) {
        return repository.findByLocationId(locationId).stream()
                .map(d -> SessionMapper.toDto(SessionEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }
}
