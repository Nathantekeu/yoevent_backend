package com.yoevent.auth_service.service;

import com.yoevent.auth_service.dto.PlatformRequest;
import com.yoevent.auth_service.dto.PlatformResponse;
import com.yoevent.auth_service.entity.Platform;
import com.yoevent.auth_service.mapper.PlatformMapper;
import com.yoevent.auth_service.repository.PlatformRepository;
import com.yoevent.auth_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlatformService {

    private final PlatformRepository repository;

    public List<PlatformResponse> findAll() {
        return repository.findAll().stream()
                .map(PlatformMapper::toDto)
                .collect(Collectors.toList());
    }

    public PlatformResponse findById(UUID id) {
        Platform entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Platform not found with id: " + id));
        return PlatformMapper.toDto(entity);
    }

    public PlatformResponse save(PlatformRequest request) {
        Platform entity = PlatformMapper.toEntity(request);
        Platform savedEntity = repository.save(entity);
        return PlatformMapper.toDto(savedEntity);
    }

    public PlatformResponse update(UUID id, PlatformRequest request) {
        Platform existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Platform not found with id: " + id));
        
        Platform updatedEntity = PlatformMapper.toEntity(request);
        updatedEntity.setUuid(id);
        // keep old created_at etc.
        
        return PlatformMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Platform not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
