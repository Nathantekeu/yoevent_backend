package com.yoevent.event_service.application.service;

import com.yoevent.event_service.infrastructure.web.dto.EventLocationRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventLocationResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.EventLocation;
import com.yoevent.event_service.infrastructure.web.mapper.EventLocationMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventLocationRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;



@Service
@RequiredArgsConstructor
public class EventLocationService {

    private final EventLocationRepository repository;

    public List<EventLocationResponse> findAll() {
        return repository.findAll().stream()
                .map(EventLocationMapper::toDto)
                .collect(Collectors.toList());
    }

    public EventLocationResponse findById(UUID id) {
        EventLocation entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventLocation not found with id: " + id));
        return EventLocationMapper.toDto(entity);
    }

    public EventLocationResponse save(EventLocationRequest request) {
        EventLocation entity = EventLocationMapper.toEntity(request);
        EventLocation saved_entity = repository.save(entity);
        return EventLocationMapper.toDto(saved_entity);
    }

    public EventLocationResponse update(UUID id, EventLocationRequest request) {
        EventLocation existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventLocation not found with id: " + id));
        
        EventLocation updated_entity = EventLocationMapper.toEntity(request);
        updated_entity.setLocationId(id);
        // keep old createdAt etc.
        
        return EventLocationMapper.toDto(repository.save(updated_entity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("EventLocation not found with id: " + id);
        }
        repository.deleteById(id);
    }
}