package com.yoevent.event_service.service;

import com.yoevent.event_service.dto.EventLocationRequest;
import com.yoevent.event_service.dto.EventLocationResponse;
import com.yoevent.event_service.entity.EventLocation;
import com.yoevent.event_service.mapper.EventLocationMapper;
import com.yoevent.event_service.repository.EventLocationRepository;
import com.yoevent.event_service.exception.ResourceNotFoundException;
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
        EventLocation savedEntity = repository.save(entity);
        return EventLocationMapper.toDto(savedEntity);
    }

    public EventLocationResponse update(UUID id, EventLocationRequest request) {
        EventLocation existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventLocation not found with id: " + id));
        
        EventLocation updatedEntity = EventLocationMapper.toEntity(request);
        updatedEntity.setLocationId(id);
        // keep old created_at etc.
        
        return EventLocationMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("EventLocation not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
