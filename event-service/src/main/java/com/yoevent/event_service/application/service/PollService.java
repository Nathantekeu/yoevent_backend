package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.port.in.PollUseCase;
import com.yoevent.event_service.domain.port.out.PollRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.PollEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.PollRequest;
import com.yoevent.event_service.infrastructure.web.dto.PollResponse;
import com.yoevent.event_service.infrastructure.web.mapper.PollMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PollService implements PollUseCase {

    private final PollRepositoryPort repository;

    @Override
    public List<PollResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> PollMapper.toDto(PollEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public PollResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> PollMapper.toDto(PollEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + id));
    }

    @Override
    public PollResponse save(PollRequest request) {
        var domain = PollEntityMapper.toDomain(PollMapper.toEntity(request));
        String tid = TenantContext.getTenantId();
        if (tid != null && !tid.isBlank()) domain.setTenantId(java.util.UUID.fromString(tid));
        var saved = repository.save(domain);
        return PollMapper.toDto(PollEntityMapper.toEntity(saved));
    }

    @Override
    public PollResponse update(UUID id, PollRequest request) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + id));
        var domain = PollEntityMapper.toDomain(PollMapper.toEntity(request));
        domain.setPollId(id);
        String tid = TenantContext.getTenantId();
        if (tid != null && !tid.isBlank()) domain.setTenantId(java.util.UUID.fromString(tid));
        return PollMapper.toDto(PollEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Poll not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
