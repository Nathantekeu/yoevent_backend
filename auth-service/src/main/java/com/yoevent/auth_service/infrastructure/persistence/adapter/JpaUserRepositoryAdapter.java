package com.yoevent.auth_service.infrastructure.persistence.adapter;

import com.yoevent.auth_service.domain.model.User;
import com.yoevent.auth_service.domain.port.out.UserRepositoryPort;
import com.yoevent.auth_service.infrastructure.persistence.entity.Tenant;
import com.yoevent.auth_service.infrastructure.persistence.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaUserRepositoryAdapter implements UserRepositoryPort {

    private final UserRepository repository;

    @Override
    public Optional<User> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return repository.findByEmail(email).map(this::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return repository.existsByEmail(email);
    }

    @Override
    public boolean existsByEmailAndTenantId(String email, UUID tenantId) {
        return repository.existsByEmailAndTenantId(email, tenantId);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    @Override
    public User save(User user) {
        return toDomain(repository.save(toEntity(user)));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public List<User> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public Optional<User> findOwnerByTenantId(UUID tenantId) {
        return repository.findFirstByTenant_TenantId(tenantId).map(this::toDomain);
    }

    private User toDomain(com.yoevent.auth_service.infrastructure.persistence.entity.User e) {
        return User.builder()
                .userId(e.getUserId())
                .tenantId(e.getTenant() != null ? e.getTenant().getTenantId() : null)
                .firstName(e.getFirstName())
                .lastName(e.getLastName())
                .email(e.getEmail())
                .phone(e.getPhone())
                .passwordHash(e.getPasswordHash())
                .avatar(e.getAvatar())
                .status(e.getStatus())
                .emailVerified(e.getEmailVerified())
                .createdAt(e.getCreatedAt())
                .lastLogin(e.getLastLogin())
                .build();
    }

    private com.yoevent.auth_service.infrastructure.persistence.entity.User toEntity(User d) {
        Tenant tenant = null;
        if (d.getTenantId() != null) {
            tenant = new Tenant();
            tenant.setTenantId(d.getTenantId());
        }
        return com.yoevent.auth_service.infrastructure.persistence.entity.User.builder()
                .userId(d.getUserId())
                .tenant(tenant)
                .firstName(d.getFirstName())
                .lastName(d.getLastName())
                .email(d.getEmail())
                .phone(d.getPhone())
                .passwordHash(d.getPasswordHash())
                .avatar(d.getAvatar())
                .status(d.getStatus())
                .emailVerified(d.getEmailVerified())
                .createdAt(d.getCreatedAt())
                .lastLogin(d.getLastLogin())
                .build();
    }
}
