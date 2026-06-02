package com.yoevent.auth_service.domain.port.in;

import com.yoevent.auth_service.domain.model.Permission;
import java.util.List;
import java.util.UUID;

public interface PermissionUseCase {
    List<Permission> findAll();
    Permission findById(UUID id);
    Permission save(Permission permission);
    Permission update(UUID id, Permission permission);
    void deleteById(UUID id);
}
