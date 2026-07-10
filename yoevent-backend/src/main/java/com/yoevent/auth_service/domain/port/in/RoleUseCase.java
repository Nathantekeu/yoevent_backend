package com.yoevent.auth_service.domain.port.in;

import com.yoevent.auth_service.domain.model.Role;
import java.util.List;
import java.util.UUID;

public interface RoleUseCase {
    List<Role> findAll();
    Role findById(UUID id);
    Role save(Role role);
    Role update(UUID id, Role role);
    void deleteById(UUID id);
}
