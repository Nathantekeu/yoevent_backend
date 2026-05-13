package com.yoevent.event_service.service;

import com.yoevent.event_service.dto.EventCategoryRequest;
import com.yoevent.event_service.dto.EventCategoryResponse;
import com.yoevent.event_service.entity.EventCategory;
import com.yoevent.event_service.mapper.EventCategoryMapper;
import com.yoevent.event_service.repository.EventCategoryRepository;
import com.yoevent.event_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventCategoryService {

    private final EventCategoryRepository repository;

    public List<EventCategoryResponse> findAll() {
        return repository.findAll().stream()
                .map(EventCategoryMapper::toDto)
                .collect(Collectors.toList());
    }

    public EventCategoryResponse findById(UUID id) {
        EventCategory entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventCategory not found with id: " + id));
        return EventCategoryMapper.toDto(entity);
    }

    public EventCategoryResponse save(EventCategoryRequest request) {
        EventCategory entity = EventCategoryMapper.toEntity(request);
        EventCategory savedEntity = repository.save(entity);
        return EventCategoryMapper.toDto(savedEntity);
    }

    public EventCategoryResponse update(UUID id, EventCategoryRequest request) {
        EventCategory existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventCategory not found with id: " + id));
        
        EventCategory updatedEntity = EventCategoryMapper.toEntity(request);
        updatedEntity.setCategoryId(id);
        // keep old created_at etc.
        
        return EventCategoryMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("EventCategory not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
