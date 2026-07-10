package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantGuard;
import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.port.in.TrackUseCase;
import com.yoevent.event_service.domain.port.out.TrackRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.TrackEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.TrackRequest;
import com.yoevent.event_service.infrastructure.web.dto.TrackResponse;
import com.yoevent.event_service.infrastructure.web.mapper.TrackMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TrackService implements TrackUseCase {

    private final TrackRepositoryPort repository;

    @Override
    public List<TrackResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> TrackMapper.toDto(TrackEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public TrackResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> TrackMapper.toDto(TrackEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("Track not found with id: " + id));
    }

    @Override
    public TrackResponse save(TrackRequest request) {
        var domain = TrackEntityMapper.toDomain(TrackMapper.toEntity(request));
        String tid = TenantContext.getTenantId();
        if (tid != null && !tid.isBlank()) {
            domain.setTenantId(java.util.UUID.fromString(tid));
        }
        var saved = repository.save(domain);
        return TrackMapper.toDto(TrackEntityMapper.toEntity(saved));
    }

    @Override
    public TrackResponse update(UUID id, TrackRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Track not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        
        var domain = TrackEntityMapper.toDomain(TrackMapper.toEntity(request));
        domain.setTrackId(id);
        String tid = TenantContext.getTenantId();
        if (tid != null && !tid.isBlank()) {
            domain.setTenantId(java.util.UUID.fromString(tid));
        }
        return TrackMapper.toDto(TrackEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Track not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        repository.deleteById(id);
    }

    @Override
    public List<TrackResponse> findByLocationId(UUID locationId) {
        return repository.findByLocationId(locationId).stream()
                .map(d -> TrackMapper.toDto(TrackEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }
}
