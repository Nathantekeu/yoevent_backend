package com.yoevent.auth_service.domain.port.in;

import com.yoevent.auth_service.domain.model.User;
import java.util.List;
import java.util.UUID;

public interface UserUseCase {
    List<User> findAll();
    User findById(UUID id);
    java.util.Optional<User> findOwnerByTenantId(UUID tenantId);
    User save(User user);
    User update(UUID id, User user);
    User blockUser(UUID id);
    User unblockUser(UUID id);
    void deleteById(UUID id);
}
