package com.yoevent.auth_service.service;

import com.yoevent.auth_service.dto.UserRequest;
import com.yoevent.auth_service.dto.UserResponse;
import com.yoevent.auth_service.entity.User;
import com.yoevent.auth_service.mapper.UserMapper;
import com.yoevent.auth_service.repository.UserRepository;
import com.yoevent.auth_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository repository;

    public List<UserResponse> findAll() {
        return repository.findAll().stream()
                .map(UserMapper::toDto)
                .collect(Collectors.toList());
    }

    public UserResponse findById(UUID id) {
        User entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return UserMapper.toDto(entity);
    }

    public UserResponse save(UserRequest request) {
        User entity = UserMapper.toEntity(request);
        User savedEntity = repository.save(entity);
        return UserMapper.toDto(savedEntity);
    }

    public UserResponse update(UUID id, UserRequest request) {
        User existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        
        User updatedEntity = UserMapper.toEntity(request);
        updatedEntity.setUserId(id);
        // keep old created_at etc.
        
        return UserMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
