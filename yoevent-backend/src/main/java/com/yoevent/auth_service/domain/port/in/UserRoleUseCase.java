package com.yoevent.auth_service.domain.port.in;

import com.yoevent.auth_service.domain.model.UserRole;
import java.util.List;
import java.util.UUID;

public interface UserRoleUseCase {
    List<UserRole> findAll();
    UserRole findById(UUID id);
    UserRole save(UserRole userRole);
    UserRole update(UUID id, UserRole userRole);
    void deleteById(UUID id);
}
