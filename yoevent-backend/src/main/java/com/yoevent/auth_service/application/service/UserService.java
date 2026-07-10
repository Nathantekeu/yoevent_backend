package com.yoevent.auth_service.application.service;

import com.yoevent.auth_service.domain.model.User;
import com.yoevent.auth_service.domain.port.in.UserUseCase;
import com.yoevent.auth_service.domain.port.out.UserRepositoryPort;
import com.yoevent.auth_service.infrastructure.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class UserService implements UserUseCase {

    private final UserRepositoryPort repository;

    @Override
    public List<User> findAll() {
        return repository.findAll();
    }

    @Override
    public User findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    @Override
    public java.util.Optional<User> findOwnerByTenantId(UUID tenantId) {
        return repository.findOwnerByTenantId(tenantId);
    }

    @Override
    public User save(User user) {
        return repository.save(user);
    }

    @Override
    public User update(UUID id, User updated) {
        User existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        if (updated.getFirstName() != null)  existing.setFirstName(updated.getFirstName());
        if (updated.getLastName() != null)   existing.setLastName(updated.getLastName());
        if (updated.getEmail() != null)      existing.setEmail(updated.getEmail());
        if (updated.getPhone() != null)      existing.setPhone(updated.getPhone());
        if (updated.getPasswordHash() != null) existing.setPasswordHash(updated.getPasswordHash());
        if (updated.getAvatar() != null)     existing.setAvatar(updated.getAvatar());
        if (updated.getStatus() != null)     existing.setStatus(updated.getStatus());
        if (updated.getEmailVerified() != null) existing.setEmailVerified(updated.getEmailVerified());
        if (updated.getLastLogin() != null)  existing.setLastLogin(updated.getLastLogin());
        if (updated.getTenantId() != null)   existing.setTenantId(updated.getTenantId());

        return repository.save(existing);
    }

    @Override
    public User blockUser(UUID id) {
        User user = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        user.setStatus("BLOCKED");
        return repository.save(user);
    }

    @Override
    public User unblockUser(UUID id) {
        User user = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        user.setStatus("ACTIVE");
        return repository.save(user);
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
