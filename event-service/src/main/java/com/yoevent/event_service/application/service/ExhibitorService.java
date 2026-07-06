package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.common.tenant.TenantGuard;

import com.yoevent.event_service.domain.port.in.ExhibitorUseCase;
import com.yoevent.event_service.domain.port.out.ExhibitorRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.ExhibitorEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.ExhibitorRequest;
import com.yoevent.event_service.infrastructure.web.dto.ExhibitorResponse;
import com.yoevent.event_service.infrastructure.web.mapper.ExhibitorMapper;
import lombok.RequiredArgsConstructor;
import com.yoevent.event_service.application.util.PageUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExhibitorService implements ExhibitorUseCase {

    private final ExhibitorRepositoryPort repository;

    @Override
    public List<ExhibitorResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> ExhibitorMapper.toDto(ExhibitorEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public Page<ExhibitorResponse> findAll(Pageable pageable) {
        return PageUtil.paginate(findAll(), pageable);
    }

    @Override
    public ExhibitorResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> ExhibitorMapper.toDto(ExhibitorEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("Exhibitor not found with id: " + id));
    }

    @Override
    public ExhibitorResponse save(ExhibitorRequest request) {
        var domain = ExhibitorEntityMapper.toDomain(ExhibitorMapper.toEntity(request));
        domain.setTenantId(UUID.fromString(TenantContext.getTenantId()));
        var saved = repository.save(domain);
        return ExhibitorMapper.toDto(ExhibitorEntityMapper.toEntity(saved));
    }

    @Override
    public ExhibitorResponse update(UUID id, ExhibitorRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exhibitor not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        var domain = ExhibitorEntityMapper.toDomain(ExhibitorMapper.toEntity(request));
        domain.setExhibitorId(id);
        domain.setTenantId(existing.getTenantId());
        return ExhibitorMapper.toDto(ExhibitorEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exhibitor not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        repository.deleteById(id);
    }

    @Override
    public List<ExhibitorResponse> findByLocationId(UUID locationId) {
        return repository.findByLocationId(locationId).stream()
                .map(d -> ExhibitorMapper.toDto(ExhibitorEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }
}
