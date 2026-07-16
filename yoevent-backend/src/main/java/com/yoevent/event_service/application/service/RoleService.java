package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.port.in.RoleUseCase;
import com.yoevent.event_service.domain.port.out.RoleRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.RoleEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.RoleRequest;
import com.yoevent.event_service.infrastructure.web.dto.RoleResponse;
import com.yoevent.event_service.infrastructure.web.mapper.RoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service("eventRoleService")
@RequiredArgsConstructor
public class RoleService implements RoleUseCase {

    private final RoleRepositoryPort repository;

    @Override
    public List<RoleResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> RoleMapper.toDto(RoleEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public List<RoleResponse> findByTenantId(UUID tenantId) {
        return repository.findByTenantId(tenantId).stream()
                .map(d -> RoleMapper.toDto(RoleEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public RoleResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> RoleMapper.toDto(RoleEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + id));
    }

    @Override
    public RoleResponse save(RoleRequest request) {
        var domain = RoleEntityMapper.toDomain(RoleMapper.toEntity(request));
        domain.setTenantId(UUID.fromString(TenantContext.getTenantId()));
        return RoleMapper.toDto(RoleEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public RoleResponse update(UUID id, RoleRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + id));
        var domain = RoleEntityMapper.toDomain(RoleMapper.toEntity(request));
        domain.setId(id);
        domain.setTenantId(existing.getTenantId());
        return RoleMapper.toDto(RoleEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Role not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
