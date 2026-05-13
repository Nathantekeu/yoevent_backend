package com.yoevent.auth_service.service;

import com.yoevent.auth_service.dto.PermissionRequest;
import com.yoevent.auth_service.dto.PermissionResponse;
import com.yoevent.auth_service.entity.Permission;
import com.yoevent.auth_service.mapper.PermissionMapper;
import com.yoevent.auth_service.repository.PermissionRepository;
import com.yoevent.auth_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PermissionService {

    private final PermissionRepository repository;

    public List<PermissionResponse> findAll() {
        return repository.findAll().stream()
                .map(PermissionMapper::toDto)
                .collect(Collectors.toList());
    }

    public PermissionResponse findById(UUID id) {
        Permission entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found with id: " + id));
        return PermissionMapper.toDto(entity);
    }

    public PermissionResponse save(PermissionRequest request) {
        Permission entity = PermissionMapper.toEntity(request);
        Permission savedEntity = repository.save(entity);
        return PermissionMapper.toDto(savedEntity);
    }

    public PermissionResponse update(UUID id, PermissionRequest request) {
        Permission existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found with id: " + id));
        
        Permission updatedEntity = PermissionMapper.toEntity(request);
        updatedEntity.setPermissionId(id);
        // keep old created_at etc.
        
        return PermissionMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Permission not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
