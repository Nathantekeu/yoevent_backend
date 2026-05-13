package com.yoevent.event_service.service;

import com.yoevent.event_service.dto.EventSettingsRequest;
import com.yoevent.event_service.dto.EventSettingsResponse;
import com.yoevent.event_service.entity.EventSettings;
import com.yoevent.event_service.mapper.EventSettingsMapper;
import com.yoevent.event_service.repository.EventSettingsRepository;
import com.yoevent.event_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventSettingsService {

    private final EventSettingsRepository repository;

    public List<EventSettingsResponse> findAll() {
        return repository.findAll().stream()
                .map(EventSettingsMapper::toDto)
                .collect(Collectors.toList());
    }

    public EventSettingsResponse findById(UUID id) {
        EventSettings entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventSettings not found with id: " + id));
        return EventSettingsMapper.toDto(entity);
    }

    public EventSettingsResponse save(EventSettingsRequest request) {
        EventSettings entity = EventSettingsMapper.toEntity(request);
        EventSettings savedEntity = repository.save(entity);
        return EventSettingsMapper.toDto(savedEntity);
    }

    public EventSettingsResponse update(UUID id, EventSettingsRequest request) {
        EventSettings existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventSettings not found with id: " + id));
        
        EventSettings updatedEntity = EventSettingsMapper.toEntity(request);
        updatedEntity.setSettingId(id);
        // keep old created_at etc.
        
        return EventSettingsMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("EventSettings not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
