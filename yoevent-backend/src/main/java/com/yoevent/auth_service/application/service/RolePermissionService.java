package com.yoevent.auth_service.application.service;

import com.yoevent.auth_service.domain.model.RolePermission;
import com.yoevent.auth_service.domain.port.in.RolePermissionUseCase;
import com.yoevent.auth_service.domain.port.out.RolePermissionRepositoryPort;
import com.yoevent.auth_service.infrastructure.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class RolePermissionService implements RolePermissionUseCase {

    private final RolePermissionRepositoryPort repository;

    @Override
    public List<RolePermission> findAll() {
        return repository.findAll();
    }

    @Override
    public RolePermission findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("RolePermission not found with id: " + id));
    }

    @Override
    public RolePermission save(RolePermission rp) {
        return repository.save(rp);
    }

    @Override
    public RolePermission update(UUID id, RolePermission rp) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("RolePermission not found with id: " + id));
        rp.setId(id);
        return repository.save(rp);
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("RolePermission not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
