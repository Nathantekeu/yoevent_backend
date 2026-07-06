package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantGuard;
import com.yoevent.common.tenant.TenantContext;

import com.yoevent.event_service.domain.port.in.SponsorshipPackageUseCase;
import com.yoevent.event_service.domain.port.out.SponsorshipPackageRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.SponsorshipPackageEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.SponsorshipPackageRequest;
import com.yoevent.event_service.infrastructure.web.dto.SponsorshipPackageResponse;
import com.yoevent.event_service.infrastructure.web.mapper.SponsorshipPackageMapper;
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
public class SponsorshipPackageService implements SponsorshipPackageUseCase {

    private final SponsorshipPackageRepositoryPort repository;

    @Override
    public List<SponsorshipPackageResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> SponsorshipPackageMapper.toDto(SponsorshipPackageEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public Page<SponsorshipPackageResponse> findAll(Pageable pageable) {
        return PageUtil.paginate(findAll(), pageable);
    }

    @Override
    public SponsorshipPackageResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> SponsorshipPackageMapper.toDto(SponsorshipPackageEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("SponsorshipPackage not found with id: " + id));
    }

    @Override
    public SponsorshipPackageResponse save(SponsorshipPackageRequest request) {
        var domain = SponsorshipPackageEntityMapper.toDomain(SponsorshipPackageMapper.toEntity(request));
        String tid = TenantContext.getTenantId();
        if (tid != null && !tid.isBlank()) {
            domain.setTenantId(java.util.UUID.fromString(tid));
        }
        var saved = repository.save(domain);
        return SponsorshipPackageMapper.toDto(SponsorshipPackageEntityMapper.toEntity(saved));
    }

    @Override
    public SponsorshipPackageResponse update(UUID id, SponsorshipPackageRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SponsorshipPackage not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        var domain = SponsorshipPackageEntityMapper.toDomain(SponsorshipPackageMapper.toEntity(request));
        domain.setPackageId(id);
        String tid = TenantContext.getTenantId();
        if (tid != null && !tid.isBlank()) {
            domain.setTenantId(java.util.UUID.fromString(tid));
        }
        return SponsorshipPackageMapper.toDto(SponsorshipPackageEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SponsorshipPackage not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        repository.deleteById(id);
    }
}
