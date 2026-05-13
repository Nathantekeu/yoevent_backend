package com.yoevent.auth_service.service;

import com.yoevent.auth_service.dto.RolePermissionRequest;
import com.yoevent.auth_service.dto.RolePermissionResponse;
import com.yoevent.auth_service.entity.RolePermission;
import com.yoevent.auth_service.mapper.RolePermissionMapper;
import com.yoevent.auth_service.repository.RolePermissionRepository;
import com.yoevent.auth_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RolePermissionService {

    private final RolePermissionRepository repository;

    public List<RolePermissionResponse> findAll() {
        return repository.findAll().stream()
                .map(RolePermissionMapper::toDto)
                .collect(Collectors.toList());
    }

    public RolePermissionResponse findById(UUID id) {
        RolePermission entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("RolePermission not found with id: " + id));
        return RolePermissionMapper.toDto(entity);
    }

    public RolePermissionResponse save(RolePermissionRequest request) {
        RolePermission entity = RolePermissionMapper.toEntity(request);
        RolePermission savedEntity = repository.save(entity);
        return RolePermissionMapper.toDto(savedEntity);
    }

    public RolePermissionResponse update(UUID id, RolePermissionRequest request) {
        RolePermission existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("RolePermission not found with id: " + id));
        
        RolePermission updatedEntity = RolePermissionMapper.toEntity(request);
        updatedEntity.setId(id);
        // keep old created_at etc.
        
        return RolePermissionMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("RolePermission not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
