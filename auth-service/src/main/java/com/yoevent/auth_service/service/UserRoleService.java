package com.yoevent.auth_service.service;

import com.yoevent.auth_service.dto.UserRoleRequest;
import com.yoevent.auth_service.dto.UserRoleResponse;
import com.yoevent.auth_service.entity.UserRole;
import com.yoevent.auth_service.mapper.UserRoleMapper;
import com.yoevent.auth_service.repository.UserRoleRepository;
import com.yoevent.auth_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserRoleService {

    private final UserRoleRepository repository;

    public List<UserRoleResponse> findAll() {
        return repository.findAll().stream()
                .map(UserRoleMapper::toDto)
                .collect(Collectors.toList());
    }

    public UserRoleResponse findById(UUID id) {
        UserRole entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("UserRole not found with id: " + id));
        return UserRoleMapper.toDto(entity);
    }

    public UserRoleResponse save(UserRoleRequest request) {
        UserRole entity = UserRoleMapper.toEntity(request);
        UserRole savedEntity = repository.save(entity);
        return UserRoleMapper.toDto(savedEntity);
    }

    public UserRoleResponse update(UUID id, UserRoleRequest request) {
        UserRole existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("UserRole not found with id: " + id));
        
        UserRole updatedEntity = UserRoleMapper.toEntity(request);
        updatedEntity.setId(id);
        // keep old created_at etc.
        
        return UserRoleMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("UserRole not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
