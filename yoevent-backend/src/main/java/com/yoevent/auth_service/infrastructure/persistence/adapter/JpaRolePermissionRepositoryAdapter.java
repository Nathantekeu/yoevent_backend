package com.yoevent.auth_service.infrastructure.persistence.adapter;

import com.yoevent.auth_service.domain.model.RolePermission;
import com.yoevent.auth_service.domain.port.out.RolePermissionRepositoryPort;
import com.yoevent.auth_service.infrastructure.persistence.repository.RolePermissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaRolePermissionRepositoryAdapter implements RolePermissionRepositoryPort {

    private final RolePermissionRepository repository;

    @Override
    public Optional<RolePermission> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    @Override
    public RolePermission save(RolePermission rp) {
        return toDomain(repository.save(toEntity(rp)));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public List<RolePermission> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    private RolePermission toDomain(com.yoevent.auth_service.infrastructure.persistence.entity.RolePermission e) {
        return RolePermission.builder()
                .id(e.getId())
                .roleId(e.getRole() != null ? e.getRole().getRoleId() : null)
                .permissionId(e.getPermission() != null ? e.getPermission().getPermissionId() : null)
                .tenantId(e.getTenantId())
                .build();
    }

    private com.yoevent.auth_service.infrastructure.persistence.entity.RolePermission toEntity(RolePermission d) {
        com.yoevent.auth_service.infrastructure.persistence.entity.Role role = null;
        if (d.getRoleId() != null) {
            role = new com.yoevent.auth_service.infrastructure.persistence.entity.Role();
            role.setRoleId(d.getRoleId());
        }
        com.yoevent.auth_service.infrastructure.persistence.entity.Permission perm = null;
        if (d.getPermissionId() != null) {
            perm = new com.yoevent.auth_service.infrastructure.persistence.entity.Permission();
            perm.setPermissionId(d.getPermissionId());
        }
        return com.yoevent.auth_service.infrastructure.persistence.entity.RolePermission.builder()
                .id(d.getId())
                .role(role)
                .permission(perm)
                .tenantId(d.getTenantId())
                .build();
    }
}
