package com.yoevent.auth_service.domain.port.in;

import com.yoevent.auth_service.domain.model.RolePermission;
import java.util.List;
import java.util.UUID;

public interface RolePermissionUseCase {
    List<RolePermission> findAll();
    RolePermission findById(UUID id);
    RolePermission save(RolePermission rolePermission);
    RolePermission update(UUID id, RolePermission rolePermission);
    void deleteById(UUID id);
}
