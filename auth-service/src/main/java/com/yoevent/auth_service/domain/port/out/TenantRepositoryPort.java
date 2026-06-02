package com.yoevent.auth_service.domain.port.out;

import com.yoevent.auth_service.domain.model.Tenant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TenantRepositoryPort {
    Optional<Tenant> findById(UUID id);
    Optional<Tenant> findBySlug(String slug);
    boolean existsBySlug(String slug);
    boolean existsById(UUID id);
    Tenant save(Tenant tenant);
    void deleteById(UUID id);
    List<Tenant> findAll();
}
