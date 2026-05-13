package com.yoevent.event_service.service;

import com.yoevent.event_service.dto.EventScheduleRequest;
import com.yoevent.event_service.dto.EventScheduleResponse;
import com.yoevent.event_service.entity.EventSchedule;
import com.yoevent.event_service.mapper.EventScheduleMapper;
import com.yoevent.event_service.repository.EventScheduleRepository;
import com.yoevent.event_service.exception.ResourceNotFoundException;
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
        EventSchedule savedEntity = repository.save(entity);
        return EventScheduleMapper.toDto(savedEntity);
    }

    public EventScheduleResponse update(UUID id, EventScheduleRequest request) {
        EventSchedule existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventSchedule not found with id: " + id));
        
        EventSchedule updatedEntity = EventScheduleMapper.toEntity(request);
        updatedEntity.setScheduleId(id);
        // keep old created_at etc.
        
        return EventScheduleMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("EventSchedule not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
