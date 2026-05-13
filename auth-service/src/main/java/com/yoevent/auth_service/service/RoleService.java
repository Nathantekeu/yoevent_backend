package com.yoevent.auth_service.service;

import com.yoevent.auth_service.dto.RoleRequest;
import com.yoevent.auth_service.dto.RoleResponse;
import com.yoevent.auth_service.entity.Role;
import com.yoevent.auth_service.mapper.RoleMapper;
import com.yoevent.auth_service.repository.RoleRepository;
import com.yoevent.auth_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository repository;

    public List<RoleResponse> findAll() {
        return repository.findAll().stream()
                .map(RoleMapper::toDto)
                .collect(Collectors.toList());
    }

    public RoleResponse findById(UUID id) {
        Role entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + id));
        return RoleMapper.toDto(entity);
    }

    public RoleResponse save(RoleRequest request) {
        Role entity = RoleMapper.toEntity(request);
        Role savedEntity = repository.save(entity);
        return RoleMapper.toDto(savedEntity);
    }

    public RoleResponse update(UUID id, RoleRequest request) {
        Role existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + id));
        
        Role updatedEntity = RoleMapper.toEntity(request);
        updatedEntity.setRoleId(id);
        // keep old created_at etc.
        
        return RoleMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Role not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
