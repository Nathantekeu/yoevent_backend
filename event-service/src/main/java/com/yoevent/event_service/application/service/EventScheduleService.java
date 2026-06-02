package com.yoevent.event_service.application.service;

import com.yoevent.event_service.infrastructure.web.dto.EventScheduleRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventScheduleResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.EventSchedule;
import com.yoevent.event_service.infrastructure.web.mapper.EventScheduleMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventScheduleRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;



@Service
@RequiredArgsConstructor
public class EventScheduleService {

    private final EventScheduleRepository repository;

    public List<EventScheduleResponse> findAll() {
        return repository.findAll().stream()
                .map(EventScheduleMapper::toDto)
                .collect(Collectors.toList());
    }

    public EventScheduleResponse findById(UUID id) {
        EventSchedule entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventSchedule not found with id: " + id));
        return EventScheduleMapper.toDto(entity);
    }

    public EventScheduleResponse save(EventScheduleRequest request) {
        EventSchedule entity = EventScheduleMapper.toEntity(request);
        EventSchedule saved_entity = repository.save(entity);
        return EventScheduleMapper.toDto(saved_entity);
    }

    public EventScheduleResponse update(UUID id, EventScheduleRequest request) {
        EventSchedule existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventSchedule not found with id: " + id));
        
        EventSchedule updated_entity = EventScheduleMapper.toEntity(request);
        updated_entity.setScheduleId(id);
        // keep old createdAt etc.
        
        return EventScheduleMapper.toDto(repository.save(updated_entity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("EventSchedule not found with id: " + id);
        }
        repository.deleteById(id);
    }
}