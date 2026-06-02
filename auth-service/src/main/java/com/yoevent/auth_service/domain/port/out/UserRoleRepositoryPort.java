package com.yoevent.auth_service.domain.port.out;

import com.yoevent.auth_service.domain.model.UserRole;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRoleRepositoryPort {
    Optional<UserRole> findById(UUID id);
    List<UserRole> findByUserId(UUID userId);
    boolean existsById(UUID id);
    UserRole save(UserRole userRole);
    void delete(UserRole userRole);
    void deleteById(UUID id);
    List<UserRole> findAll();
}
