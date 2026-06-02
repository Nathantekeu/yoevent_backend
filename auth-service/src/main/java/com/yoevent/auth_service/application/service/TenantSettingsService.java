package com.yoevent.auth_service.application.service;

import com.yoevent.auth_service.domain.model.TenantSettings;
import com.yoevent.auth_service.domain.port.in.TenantSettingsUseCase;
import com.yoevent.auth_service.domain.port.out.TenantSettingsRepositoryPort;
import com.yoevent.auth_service.infrastructure.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class TenantSettingsService implements TenantSettingsUseCase {

    private final TenantSettingsRepositoryPort repository;

    @Override
    public List<TenantSettings> findAll() {
        return repository.findAll();
    }

    @Override
    public TenantSettings findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TenantSettings not found with id: " + id));
    }

    @Override
    public TenantSettings findByCustomDomain(String domain) {
        return repository.findByCustomDomain(domain)
                .orElseThrow(() -> new ResourceNotFoundException("TenantSettings not found for domain: " + domain));
    }

    @Override
    public TenantSettings findByTenantId(UUID tenantId) {
        return repository.findByTenantId(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("TenantSettings not found for tenant: " + tenantId));
    }

    @Override
    public TenantSettings save(TenantSettings settings) {
        return repository.save(settings);
    }

    @Override
    public TenantSettings update(UUID id, TenantSettings settings) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TenantSettings not found with id: " + id));
        settings.setSettingId(id);
        return repository.save(settings);
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("TenantSettings not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
