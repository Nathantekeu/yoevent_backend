package com.yoevent.auth_service.service;

import com.yoevent.auth_service.dto.TenantRequest;
import com.yoevent.auth_service.dto.TenantResponse;
import com.yoevent.auth_service.entity.Tenant;
import com.yoevent.auth_service.mapper.TenantMapper;
import com.yoevent.auth_service.repository.TenantRepository;
import com.yoevent.auth_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TenantService {

    private final TenantRepository repository;

    public List<TenantResponse> findAll() {
        return repository.findAll().stream()
                .map(TenantMapper::toDto)
                .collect(Collectors.toList());
    }

    public TenantResponse findById(UUID id) {
        Tenant entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with id: " + id));
        return TenantMapper.toDto(entity);
    }

    public TenantResponse save(TenantRequest request) {
        Tenant entity = TenantMapper.toEntity(request);
        Tenant savedEntity = repository.save(entity);
        return TenantMapper.toDto(savedEntity);
    }

    public TenantResponse update(UUID id, TenantRequest request) {
        Tenant existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with id: " + id));
        
        Tenant updatedEntity = TenantMapper.toEntity(request);
        updatedEntity.setTenantId(id);
        // keep old created_at etc.
        
        return TenantMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Tenant not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
