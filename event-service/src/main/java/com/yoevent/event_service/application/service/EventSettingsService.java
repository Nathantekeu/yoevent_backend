package com.yoevent.event_service.application.service;

import com.yoevent.event_service.infrastructure.web.dto.EventSettingsRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventSettingsResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.EventSettings;
import com.yoevent.event_service.infrastructure.web.mapper.EventSettingsMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventSettingsRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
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
        EventSettings saved_entity = repository.save(entity);
        return EventSettingsMapper.toDto(saved_entity);
    }

    public EventSettingsResponse update(UUID id, EventSettingsRequest request) {
        EventSettings existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventSettings not found with id: " + id));
        
        EventSettings updated_entity = EventSettingsMapper.toEntity(request);
        updated_entity.setSettingId(id);
        // keep old createdAt etc.
        
        return EventSettingsMapper.toDto(repository.save(updated_entity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("EventSettings not found with id: " + id);
        }
        repository.deleteById(id);
    }
}