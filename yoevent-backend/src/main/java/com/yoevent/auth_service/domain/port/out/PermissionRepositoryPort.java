package com.yoevent.auth_service.domain.port.out;

import com.yoevent.auth_service.domain.model.Permission;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PermissionRepositoryPort {
    Optional<Permission> findById(UUID id);
    boolean existsById(UUID id);
    Permission save(Permission permission);
    void deleteById(UUID id);
    List<Permission> findAll();
}
