package com.yoevent.event_service.application.service;

import com.yoevent.event_service.infrastructure.web.dto.SavedEventRequest;
import com.yoevent.event_service.infrastructure.web.dto.SavedEventResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Event;
import com.yoevent.event_service.infrastructure.persistence.entity.SavedEvent;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.web.mapper.SavedEventMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventRepository;
import com.yoevent.event_service.infrastructure.persistence.repository.SavedEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;



@Service
@RequiredArgsConstructor
public class SavedEventService {

    private final SavedEventRepository repository;
    private final EventRepository event_repository;

    public List<SavedEventResponse> findByUserId(UUID userId) {
        return repository.findByUserId(userId).stream()
                .map(SavedEventMapper::toDto)
                .collect(Collectors.toList());
    }

    public SavedEventResponse save(SavedEventRequest request) {
        if (repository.existsByUserIdAndEvent_EventId(request.getUserId(), request.getEventId())) {
            throw new IllegalArgumentException("Event is already saved by this user");
        }

        Event event = event_repository.findById(request.getEventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        SavedEvent entity = SavedEventMapper.toEntity(request, event);
        entity.setCreatedAt(LocalDateTime.now());
        
        SavedEvent saved_entity = repository.save(entity);
        return SavedEventMapper.toDto(saved_entity);
    }

    public void deleteById(UUID id) {
        repository.deleteById(id);
    }
    
    public void deleteByUserIdAndEventId(UUID userId, UUID eventId) {
        SavedEvent saved = repository.findByUserIdAndEvent_EventId(userId, eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Saved event not found"));
        repository.delete(saved);
    }
}