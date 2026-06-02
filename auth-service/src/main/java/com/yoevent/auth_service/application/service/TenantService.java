package com.yoevent.auth_service.application.service;

import com.yoevent.auth_service.domain.model.Tenant;
import com.yoevent.auth_service.domain.model.TenantSettings;
import com.yoevent.auth_service.domain.port.in.TenantUseCase;
import com.yoevent.auth_service.domain.port.out.TenantRepositoryPort;
import com.yoevent.auth_service.domain.port.out.TenantSettingsRepositoryPort;
import com.yoevent.auth_service.infrastructure.exception.BadRequestException;
import com.yoevent.auth_service.infrastructure.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class TenantService implements TenantUseCase {

    private final TenantRepositoryPort repository;
    private final TenantSettingsRepositoryPort settingsRepository;

    @Override
    public List<Tenant> findAll() {
        return repository.findAll();
    }

    @Override
    public Tenant findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with id: " + id));
    }

    @Override
    public Tenant findBySlug(String slug) {
        return repository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with slug: " + slug));
    }

    @Override
    @Transactional
    public Tenant save(Tenant tenant) {
        if (tenant.getSlug() != null && repository.existsBySlug(tenant.getSlug())) {
            throw new BadRequestException("Slug '" + tenant.getSlug() + "' is already taken");
        }
        tenant.setCreatedAt(LocalDateTime.now());
        Tenant saved = repository.save(tenant);

        settingsRepository.save(TenantSettings.builder()
                .tenantId(saved.getTenantId())
                .timezone("UTC")
                .language("en")
                .currency("USD")
                .build());

        return saved;
    }

    @Override
    public Tenant update(UUID id, Tenant tenant) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with id: " + id));
        tenant.setTenantId(id);
        return repository.save(tenant);
    }

    @Override
    public Tenant upgradeToOrganization(UUID id) {
        Tenant tenant = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with id: " + id));
        if ("ORGANIZATION".equals(tenant.getType())) {
            throw new BadRequestException("Tenant is already an ORGANIZATION");
        }
        tenant.setType("ORGANIZATION");
        return repository.save(tenant);
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Tenant not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
