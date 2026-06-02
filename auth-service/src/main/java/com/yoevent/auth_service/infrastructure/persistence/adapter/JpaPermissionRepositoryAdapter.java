package com.yoevent.auth_service.infrastructure.persistence.adapter;

import com.yoevent.auth_service.domain.model.Permission;
import com.yoevent.auth_service.domain.port.out.PermissionRepositoryPort;
import com.yoevent.auth_service.infrastructure.persistence.repository.PermissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaPermissionRepositoryAdapter implements PermissionRepositoryPort {

    private final PermissionRepository repository;

    @Override
    public Optional<Permission> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    @Override
    public Permission save(Permission permission) {
        return toDomain(repository.save(toEntity(permission)));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public List<Permission> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    private Permission toDomain(com.yoevent.auth_service.infrastructure.persistence.entity.Permission e) {
        return Permission.builder()
                .permissionId(e.getPermissionId())
                .tenantId(e.getTenantId())
                .name(e.getName())
                .description(e.getDescription())
                .module(e.getModule())
                .build();
    }

    private com.yoevent.auth_service.infrastructure.persistence.entity.Permission toEntity(Permission d) {
        return com.yoevent.auth_service.infrastructure.persistence.entity.Permission.builder()
                .permissionId(d.getPermissionId())
                .tenantId(d.getTenantId())
                .name(d.getName())
                .description(d.getDescription())
                .module(d.getModule())
                .build();
    }
}
