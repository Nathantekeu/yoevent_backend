package com.yoevent.event_service.service;

import com.yoevent.event_service.dto.EventTypeRequest;
import com.yoevent.event_service.dto.EventTypeResponse;
import com.yoevent.event_service.entity.EventType;
import com.yoevent.event_service.mapper.EventTypeMapper;
import com.yoevent.event_service.repository.EventTypeRepository;
import com.yoevent.event_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventTypeService {

    private final EventTypeRepository repository;

    public List<EventTypeResponse> findAll() {
        return repository.findAll().stream()
                .map(EventTypeMapper::toDto)
                .collect(Collectors.toList());
    }

    public EventTypeResponse findById(UUID id) {
        EventType entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventType not found with id: " + id));
        return EventTypeMapper.toDto(entity);
    }

    public EventTypeResponse save(EventTypeRequest request) {
        EventType entity = EventTypeMapper.toEntity(request);
        EventType savedEntity = repository.save(entity);
        return EventTypeMapper.toDto(savedEntity);
    }

    public EventTypeResponse update(UUID id, EventTypeRequest request) {
        EventType existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventType not found with id: " + id));
        
        EventType updatedEntity = EventTypeMapper.toEntity(request);
        updatedEntity.setTypeId(id);
        // keep old created_at etc.
        
        return EventTypeMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("EventType not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
