package com.yoevent.event_service.application.service;

import com.yoevent.event_service.infrastructure.web.dto.EventTypeRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventTypeResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.EventType;
import com.yoevent.event_service.infrastructure.web.mapper.EventTypeMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventTypeRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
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
        EventType saved_entity = repository.save(entity);
        return EventTypeMapper.toDto(saved_entity);
    }

    public EventTypeResponse update(UUID id, EventTypeRequest request) {
        EventType existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventType not found with id: " + id));
        
        EventType updated_entity = EventTypeMapper.toEntity(request);
        updated_entity.setTypeId(id);
        // keep old createdAt etc.
        
        return EventTypeMapper.toDto(repository.save(updated_entity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("EventType not found with id: " + id);
        }
        repository.deleteById(id);
    }
}