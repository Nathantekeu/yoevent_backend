package com.yoevent.auth_service.application.service;

import com.yoevent.auth_service.domain.model.UserRole;
import com.yoevent.auth_service.domain.port.in.UserRoleUseCase;
import com.yoevent.auth_service.domain.port.out.UserRoleRepositoryPort;
import com.yoevent.auth_service.infrastructure.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class UserRoleService implements UserRoleUseCase {

    private final UserRoleRepositoryPort repository;

    @Override
    public List<UserRole> findAll() {
        return repository.findAll();
    }

    @Override
    public UserRole findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("UserRole not found with id: " + id));
    }

    @Override
    public UserRole save(UserRole userRole) {
        return repository.save(userRole);
    }

    @Override
    public UserRole update(UUID id, UserRole userRole) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("UserRole not found with id: " + id));
        userRole.setId(id);
        return repository.save(userRole);
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("UserRole not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
