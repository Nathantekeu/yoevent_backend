package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.port.in.EventCategoryUseCase;
import com.yoevent.event_service.domain.port.out.EventCategoryRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.EventCategoryEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.EventCategoryRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventCategoryResponse;
import com.yoevent.event_service.infrastructure.web.mapper.EventCategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventCategoryService implements EventCategoryUseCase {

    private final EventCategoryRepositoryPort repository;

    @Override
    public List<EventCategoryResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> EventCategoryMapper.toDto(EventCategoryEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public EventCategoryResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> EventCategoryMapper.toDto(EventCategoryEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("EventCategory not found with id: " + id));
    }

    @Override
    public EventCategoryResponse save(EventCategoryRequest request) {
        var domain = EventCategoryEntityMapper.toDomain(EventCategoryMapper.toEntity(request));
        String tid = TenantContext.getTenantId();
        if (tid != null && !tid.isBlank()) {
            domain.setTenantId(UUID.fromString(tid));
        }
        var saved = repository.save(domain);
        return EventCategoryMapper.toDto(EventCategoryEntityMapper.toEntity(saved));
    }

    @Override
    public EventCategoryResponse update(UUID id, EventCategoryRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventCategory not found with id: " + id));
        var domain = EventCategoryEntityMapper.toDomain(EventCategoryMapper.toEntity(request));
        domain.setCategoryId(id);
        domain.setTenantId(existing.getTenantId());
        return EventCategoryMapper.toDto(EventCategoryEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("EventCategory not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
