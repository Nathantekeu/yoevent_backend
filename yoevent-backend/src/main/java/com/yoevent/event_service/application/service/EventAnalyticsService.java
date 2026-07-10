package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.port.in.EventAnalyticsUseCase;
import com.yoevent.event_service.domain.port.out.EventAnalyticsRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.EventAnalyticsEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.EventAnalyticsRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventAnalyticsResponse;
import com.yoevent.event_service.infrastructure.web.mapper.EventAnalyticsMapper;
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
public class EventAnalyticsService implements EventAnalyticsUseCase {

    private final EventAnalyticsRepositoryPort repository;

    @Override
    public List<EventAnalyticsResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> EventAnalyticsMapper.toDto(EventAnalyticsEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public Page<EventAnalyticsResponse> findAll(Pageable pageable) {
        return PageUtil.paginate(findAll(), pageable);
    }

    @Override
    public EventAnalyticsResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> EventAnalyticsMapper.toDto(EventAnalyticsEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("EventAnalytics not found with id: " + id));
    }

    @Override
    public EventAnalyticsResponse save(EventAnalyticsRequest request) {
        var domain = EventAnalyticsEntityMapper.toDomain(EventAnalyticsMapper.toEntity(request));
        domain.setTenantId(UUID.fromString(TenantContext.getTenantId()));
        var saved = repository.save(domain);
        return EventAnalyticsMapper.toDto(EventAnalyticsEntityMapper.toEntity(saved));
    }

    @Override
    public EventAnalyticsResponse update(UUID id, EventAnalyticsRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventAnalytics not found with id: " + id));
        var domain = EventAnalyticsEntityMapper.toDomain(EventAnalyticsMapper.toEntity(request));
        domain.setAnalyticsId(id);
        domain.setTenantId(existing.getTenantId());
        return EventAnalyticsMapper.toDto(EventAnalyticsEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("EventAnalytics not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
