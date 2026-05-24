package com.yoevent.auth_service.service;

import com.yoevent.auth_service.dto.TenantRequest;
import com.yoevent.auth_service.dto.TenantResponse;
import com.yoevent.auth_service.entity.Tenant;
import com.yoevent.auth_service.entity.TenantSettings;
import com.yoevent.auth_service.exception.BadRequestException;
import com.yoevent.auth_service.exception.ResourceNotFoundException;
import com.yoevent.auth_service.mapper.TenantMapper;
import com.yoevent.auth_service.repository.TenantRepository;
import com.yoevent.auth_service.repository.TenantSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TenantService {

    private final TenantRepository repository;
    private final TenantSettingsRepository settingsRepository;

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

    @Transactional
    public TenantResponse save(TenantRequest request) {
        if (request.getSlug() != null && repository.existsBySlug(request.getSlug())) {
            throw new BadRequestException("Slug '" + request.getSlug() + "' is already taken");
        }
        Tenant entity = TenantMapper.toEntity(request);
        entity.setCreatedAt(LocalDateTime.now());
        Tenant saved = repository.save(entity);

        settingsRepository.save(TenantSettings.builder()
                .tenant(saved)
                .timezone("UTC")
                .language("en")
                .currency("USD")
                .build());

        return TenantMapper.toDto(saved);
    }

    public TenantResponse update(UUID id, TenantRequest request) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with id: " + id));
        Tenant updatedEntity = TenantMapper.toEntity(request);
        updatedEntity.setTenantId(id);
        return TenantMapper.toDto(repository.save(updatedEntity));
    }

    /** Upgrade an INDIVIDUAL tenant to an ORGANIZATION. */
    public TenantResponse upgradeToOrganization(UUID id) {
        Tenant tenant = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with id: " + id));
        if ("ORGANIZATION".equals(tenant.getType())) {
            throw new BadRequestException("Tenant is already an ORGANIZATION");
        }
        tenant.setType("ORGANIZATION");
        return TenantMapper.toDto(repository.save(tenant));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Tenant not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
