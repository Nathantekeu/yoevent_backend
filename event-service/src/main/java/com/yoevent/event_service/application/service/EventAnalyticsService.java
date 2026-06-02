package com.yoevent.event_service.application.service;

import com.yoevent.event_service.infrastructure.web.dto.EventAnalyticsRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventAnalyticsResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.EventAnalytics;
import com.yoevent.event_service.infrastructure.web.mapper.EventAnalyticsMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventAnalyticsRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;



@Service
@RequiredArgsConstructor
public class EventAnalyticsService {

    private final EventAnalyticsRepository repository;

    public List<EventAnalyticsResponse> findAll() {
        return repository.findAll().stream()
                .map(EventAnalyticsMapper::toDto)
                .collect(Collectors.toList());
    }

    public EventAnalyticsResponse findById(UUID id) {
        EventAnalytics entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventAnalytics not found with id: " + id));
        return EventAnalyticsMapper.toDto(entity);
    }

    public EventAnalyticsResponse save(EventAnalyticsRequest request) {
        EventAnalytics entity = EventAnalyticsMapper.toEntity(request);
        EventAnalytics saved_entity = repository.save(entity);
        return EventAnalyticsMapper.toDto(saved_entity);
    }

    public EventAnalyticsResponse update(UUID id, EventAnalyticsRequest request) {
        EventAnalytics existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventAnalytics not found with id: " + id));
        
        EventAnalytics updated_entity = EventAnalyticsMapper.toEntity(request);
        updated_entity.setAnalyticsId(id);
        // keep old createdAt etc.
        
        return EventAnalyticsMapper.toDto(repository.save(updated_entity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("EventAnalytics not found with id: " + id);
        }
        repository.deleteById(id);
    }
}