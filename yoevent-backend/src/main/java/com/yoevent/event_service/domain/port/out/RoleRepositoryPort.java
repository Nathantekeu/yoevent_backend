package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.Role;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoleRepositoryPort {
    Optional<Role> findById(UUID id);
    List<Role> findAll();
    List<Role> findByTenantId(UUID tenantId);
    Role save(Role entity);
    void deleteById(UUID id);
    boolean existsById(UUID id);
}
