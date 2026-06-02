package com.yoevent.auth_service.domain.port.out;

import com.yoevent.auth_service.domain.model.Role;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoleRepositoryPort {
    Optional<Role> findById(UUID id);
    Optional<Role> findByName(String name);
    boolean existsById(UUID id);
    Role save(Role role);
    void deleteById(UUID id);
    List<Role> findAll();
}
