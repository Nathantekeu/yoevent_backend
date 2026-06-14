package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantGuard;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.port.in.NetworkingUseCase;
import com.yoevent.event_service.domain.port.out.NetworkingRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.NetworkingEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.NetworkingRequest;
import com.yoevent.event_service.infrastructure.web.dto.NetworkingResponse;
import com.yoevent.event_service.infrastructure.web.mapper.NetworkingMapper;
import lombok.RequiredArgsConstructor;
import com.yoevent.event_service.application.util.PageUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NetworkingService implements NetworkingUseCase {

    private final NetworkingRepositoryPort repository;

    @Override
    public List<NetworkingResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> NetworkingMapper.toDto(NetworkingEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public Page<NetworkingResponse> findAll(Pageable pageable) {
        return PageUtil.paginate(findAll(), pageable);
    }

    @Override
    public NetworkingResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> NetworkingMapper.toDto(NetworkingEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("Networking not found with id: " + id));
    }

    @Override
    public NetworkingResponse save(NetworkingRequest request) {
        var domain = NetworkingEntityMapper.toDomain(NetworkingMapper.toEntity(request));
        String tid = TenantContext.getTenantId();
        if (tid != null && !tid.isBlank()) domain.setTenantId(java.util.UUID.fromString(tid));
        var saved = repository.save(domain);
        return NetworkingMapper.toDto(NetworkingEntityMapper.toEntity(saved));
    }

    @Override
    public NetworkingResponse update(UUID id, NetworkingRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Networking not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        var domain = NetworkingEntityMapper.toDomain(NetworkingMapper.toEntity(request));
        domain.setConnectionId(id);
        String tid = TenantContext.getTenantId();
        if (tid != null && !tid.isBlank()) domain.setTenantId(java.util.UUID.fromString(tid));
        return NetworkingMapper.toDto(NetworkingEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Networking not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        repository.deleteById(id);
    }
}
