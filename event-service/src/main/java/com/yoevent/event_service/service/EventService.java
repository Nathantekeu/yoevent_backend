package com.yoevent.event_service.service;

import com.yoevent.event_service.dto.EventRequest;
import com.yoevent.event_service.dto.EventResponse;
import com.yoevent.event_service.entity.Event;
import com.yoevent.event_service.mapper.EventMapper;
import com.yoevent.event_service.repository.EventRepository;
import com.yoevent.event_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository repository;

    public List<EventResponse> findAll() {
        return repository.findAll().stream()
                .map(EventMapper::toDto)
                .collect(Collectors.toList());
    }

    public EventResponse findById(UUID id) {
        Event entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));
        return EventMapper.toDto(entity);
    }

    public EventResponse save(EventRequest request) {
        Event entity = EventMapper.toEntity(request);
        Event savedEntity = repository.save(entity);
        return EventMapper.toDto(savedEntity);
    }

    public EventResponse update(UUID id, EventRequest request) {
        Event existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));
        
        Event updatedEntity = EventMapper.toEntity(request);
        updatedEntity.setEventId(id);
        // keep old created_at etc.
        
        return EventMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Event not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
