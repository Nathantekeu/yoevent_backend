package com.yoevent.event_service.application.service;

import com.yoevent.event_service.infrastructure.web.dto.EventCategoryRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventCategoryResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.EventCategory;
import com.yoevent.event_service.infrastructure.web.mapper.EventCategoryMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventCategoryRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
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
        EventCategory saved_entity = repository.save(entity);
        return EventCategoryMapper.toDto(saved_entity);
    }

    public EventCategoryResponse update(UUID id, EventCategoryRequest request) {
        EventCategory existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventCategory not found with id: " + id));
        
        EventCategory updated_entity = EventCategoryMapper.toEntity(request);
        updated_entity.setCategoryId(id);
        // keep old createdAt etc.
        
        return EventCategoryMapper.toDto(repository.save(updated_entity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("EventCategory not found with id: " + id);
        }
        repository.deleteById(id);
    }
}