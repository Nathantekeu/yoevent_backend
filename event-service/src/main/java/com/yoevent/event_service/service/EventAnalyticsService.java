package com.yoevent.event_service.service;

import com.yoevent.event_service.dto.EventAnalyticsRequest;
import com.yoevent.event_service.dto.EventAnalyticsResponse;
import com.yoevent.event_service.entity.EventAnalytics;
import com.yoevent.event_service.mapper.EventAnalyticsMapper;
import com.yoevent.event_service.repository.EventAnalyticsRepository;
import com.yoevent.event_service.exception.ResourceNotFoundException;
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
        EventAnalytics savedEntity = repository.save(entity);
        return EventAnalyticsMapper.toDto(savedEntity);
    }

    public EventAnalyticsResponse update(UUID id, EventAnalyticsRequest request) {
        EventAnalytics existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventAnalytics not found with id: " + id));
        
        EventAnalytics updatedEntity = EventAnalyticsMapper.toEntity(request);
        updatedEntity.setAnalyticsId(id);
        // keep old created_at etc.
        
        return EventAnalyticsMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("EventAnalytics not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
