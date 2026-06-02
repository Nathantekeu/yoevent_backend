package com.yoevent.auth_service.domain.port.out;

import com.yoevent.auth_service.domain.model.RolePermission;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RolePermissionRepositoryPort {
    Optional<RolePermission> findById(UUID id);
    boolean existsById(UUID id);
    RolePermission save(RolePermission rolePermission);
    void deleteById(UUID id);
    List<RolePermission> findAll();
}
