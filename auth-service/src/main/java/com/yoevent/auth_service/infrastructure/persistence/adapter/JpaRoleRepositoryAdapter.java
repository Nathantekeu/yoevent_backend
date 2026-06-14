package com.yoevent.auth_service.infrastructure.persistence.adapter;

import com.yoevent.auth_service.domain.model.Role;
import com.yoevent.auth_service.domain.port.out.RoleRepositoryPort;
import com.yoevent.auth_service.infrastructure.persistence.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaRoleRepositoryAdapter implements RoleRepositoryPort {

    private final RoleRepository repository;

    @Override
    public Optional<Role> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Role> findByName(String name) {
        return repository.findFirstByName(name).map(this::toDomain);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    @Override
    public Role save(Role role) {
        return toDomain(repository.save(toEntity(role)));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public List<Role> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    private Role toDomain(com.yoevent.auth_service.infrastructure.persistence.entity.Role e) {
        return Role.builder()
                .roleId(e.getRoleId())
                .tenantId(e.getTenant() != null ? e.getTenant().getTenantId() : null)
                .name(e.getName())
                .description(e.getDescription())
                .level(e.getLevel())
                .build();
    }

    private com.yoevent.auth_service.infrastructure.persistence.entity.Role toEntity(Role d) {
        com.yoevent.auth_service.infrastructure.persistence.entity.Tenant tenant = null;
        if (d.getTenantId() != null) {
            tenant = new com.yoevent.auth_service.infrastructure.persistence.entity.Tenant();
            tenant.setTenantId(d.getTenantId());
        }
        return com.yoevent.auth_service.infrastructure.persistence.entity.Role.builder()
                .roleId(d.getRoleId())
                .tenant(tenant)
                .name(d.getName())
                .description(d.getDescription())
                .level(d.getLevel())
                .build();
    }
}
