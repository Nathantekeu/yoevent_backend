package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.port.in.VolunteerOpeningUseCase;
import com.yoevent.event_service.domain.port.out.VolunteerOpeningRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.VolunteerOpeningEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.VolunteerOpeningRequest;
import com.yoevent.event_service.infrastructure.web.dto.VolunteerOpeningResponse;
import com.yoevent.event_service.infrastructure.web.mapper.VolunteerOpeningMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VolunteerOpeningService implements VolunteerOpeningUseCase {

    private final VolunteerOpeningRepositoryPort repository;

    @Override
    public List<VolunteerOpeningResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> VolunteerOpeningMapper.toDto(VolunteerOpeningEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public VolunteerOpeningResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> VolunteerOpeningMapper.toDto(VolunteerOpeningEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("VolunteerOpening not found with id: " + id));
    }

    @Override
    public VolunteerOpeningResponse save(VolunteerOpeningRequest request) {
        var domain = VolunteerOpeningEntityMapper.toDomain(VolunteerOpeningMapper.toEntity(request));
        domain.setTenantId(UUID.fromString(TenantContext.getTenantId()));
        var saved = repository.save(domain);
        return VolunteerOpeningMapper.toDto(VolunteerOpeningEntityMapper.toEntity(saved));
    }

    @Override
    public VolunteerOpeningResponse update(UUID id, VolunteerOpeningRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("VolunteerOpening not found with id: " + id));
        var domain = VolunteerOpeningEntityMapper.toDomain(VolunteerOpeningMapper.toEntity(request));
        domain.setOpeningId(id);
        domain.setTenantId(existing.getTenantId());
        return VolunteerOpeningMapper.toDto(VolunteerOpeningEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("VolunteerOpening not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
