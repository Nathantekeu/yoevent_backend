package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantGuard;

import com.yoevent.event_service.domain.port.in.SponsorUseCase;
import com.yoevent.event_service.domain.port.out.SponsorRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.SponsorEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.SponsorRequest;
import com.yoevent.event_service.infrastructure.web.dto.SponsorResponse;
import com.yoevent.event_service.infrastructure.web.mapper.SponsorMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SponsorService implements SponsorUseCase {

    private final SponsorRepositoryPort repository;

    @Override
    public List<SponsorResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> SponsorMapper.toDto(SponsorEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public Page<SponsorResponse> findAll(Pageable pageable) {
        return com.yoevent.event_service.application.util.PageUtil.paginate(findAll(), pageable);
    }

    @Override
    public SponsorResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> SponsorMapper.toDto(SponsorEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("Sponsor not found with id: " + id));
    }

    @Override
    public SponsorResponse save(SponsorRequest request) {
        var domain = SponsorEntityMapper.toDomain(SponsorMapper.toEntity(request));
        var saved = repository.save(domain);
        return SponsorMapper.toDto(SponsorEntityMapper.toEntity(saved));
    }

    @Override
    public SponsorResponse update(UUID id, SponsorRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sponsor not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        var domain = SponsorEntityMapper.toDomain(SponsorMapper.toEntity(request));
        domain.setSponsorId(id);
        return SponsorMapper.toDto(SponsorEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sponsor not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        repository.deleteById(id);
    }
}
