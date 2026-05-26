package com.yoevent.auth_service.service;

import com.yoevent.auth_service.dto.TenantSettingsRequest;
import com.yoevent.auth_service.dto.TenantSettingsResponse;
import com.yoevent.auth_service.entity.TenantSettings;
import com.yoevent.auth_service.mapper.TenantSettingsMapper;
import com.yoevent.auth_service.repository.TenantSettingsRepository;
import com.yoevent.auth_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TenantSettingsService {

    private final TenantSettingsRepository repository;

    public List<TenantSettingsResponse> findAll() {
        return repository.findAll().stream()
                .map(TenantSettingsMapper::toDto)
                .collect(Collectors.toList());
    }

    public TenantSettingsResponse findById(UUID id) {
        TenantSettings entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TenantSettings not found with id: " + id));
        return TenantSettingsMapper.toDto(entity);
    }

    public TenantSettingsResponse findByCustomDomain(String domain) {
        TenantSettings entity = repository.findByCustomDomain(domain)
                .orElseThrow(() -> new ResourceNotFoundException("TenantSettings not found for domain: " + domain));
        return TenantSettingsMapper.toDto(entity);
    }

    public TenantSettingsResponse save(TenantSettingsRequest request) {
        TenantSettings entity = TenantSettingsMapper.toEntity(request);
        TenantSettings savedEntity = repository.save(entity);
        return TenantSettingsMapper.toDto(savedEntity);
    }

    public TenantSettingsResponse update(UUID id, TenantSettingsRequest request) {
        TenantSettings existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TenantSettings not found with id: " + id));
        
        TenantSettings updatedEntity = TenantSettingsMapper.toEntity(request);
        updatedEntity.setSettingId(id);
        // keep old created_at etc.
        
        return TenantSettingsMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("TenantSettings not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
