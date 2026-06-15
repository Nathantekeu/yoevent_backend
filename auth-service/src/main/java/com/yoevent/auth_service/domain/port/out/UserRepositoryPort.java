package com.yoevent.auth_service.domain.port.out;

import com.yoevent.auth_service.domain.model.User;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepositoryPort {
    Optional<User> findById(UUID id);
    Optional<User> findByEmail(String email);
    Optional<User> findOwnerByTenantId(UUID tenantId);
    boolean existsByEmail(String email);
    boolean existsByEmailAndTenantId(String email, UUID tenantId);
    boolean existsById(UUID id);
    User save(User user);
    void deleteById(UUID id);
    List<User> findAll();
}
