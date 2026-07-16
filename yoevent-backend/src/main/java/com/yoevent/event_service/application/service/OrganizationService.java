package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.port.in.OrganizationUseCase;
import com.yoevent.event_service.domain.port.out.OrganizationRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.OrganizationEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.OrganizationRequest;
import com.yoevent.event_service.infrastructure.web.dto.OrganizationResponse;
import com.yoevent.event_service.infrastructure.web.mapper.OrganizationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service("eventOrganizationService")
@RequiredArgsConstructor
public class OrganizationService implements OrganizationUseCase {

    private final OrganizationRepositoryPort repository;

    @Override
    public List<OrganizationResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> OrganizationMapper.toDto(OrganizationEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public OrganizationResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> OrganizationMapper.toDto(OrganizationEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found with id: " + id));
    }

    @Override
    public OrganizationResponse save(OrganizationRequest request) {
        var domain = OrganizationEntityMapper.toDomain(OrganizationMapper.toEntity(request));
        domain.setTenantId(UUID.fromString(TenantContext.getTenantId()));
        return OrganizationMapper.toDto(OrganizationEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public OrganizationResponse update(UUID id, OrganizationRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found with id: " + id));
        var domain = OrganizationEntityMapper.toDomain(OrganizationMapper.toEntity(request));
        domain.setId(id);
        domain.setTenantId(existing.getTenantId());
        return OrganizationMapper.toDto(OrganizationEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Organization not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
