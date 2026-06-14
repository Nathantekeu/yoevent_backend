package com.yoevent.event_service.application.service;

import com.yoevent.event_service.domain.model.Event;
import com.yoevent.event_service.domain.model.SavedEvent;
import com.yoevent.event_service.domain.port.in.SavedEventUseCase;
import com.yoevent.event_service.domain.port.out.EventRepositoryPort;
import com.yoevent.event_service.domain.port.out.SavedEventRepositoryPort;
import com.yoevent.event_service.application.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.SavedEventEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.SavedEventRequest;
import com.yoevent.event_service.infrastructure.web.dto.SavedEventResponse;
import com.yoevent.event_service.infrastructure.web.mapper.SavedEventMapper;
import com.yoevent.event_service.application.util.PageUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SavedEventService implements SavedEventUseCase {

    private final SavedEventRepositoryPort repository;
    private final EventRepositoryPort eventRepository;

    @Override
    public List<SavedEventResponse> findByUserId(UUID userId) {
        return repository.findByUserId(userId).stream()
                .map(saved -> SavedEventMapper.toDto(SavedEventEntityMapper.toEntity(saved)))
                .collect(Collectors.toList());
    }

    @Override
    public Page<SavedEventResponse> findByUserId(UUID userId, Pageable pageable) {
        return PageUtil.paginate(findByUserId(userId), pageable);
    }

    @Override
    public SavedEventResponse save(SavedEventRequest request) {
        if (repository.existsByUserIdAndEventId(request.getUserId(), request.getEventId())) {
            throw new IllegalArgumentException("Event is already saved by this user");
        }

        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        SavedEvent domain = SavedEvent.builder()
                .userId(request.getUserId())
                .tenantId(request.getTenantId())
                .event(event)
                .createdAt(LocalDateTime.now())
                .build();

        SavedEvent saved = repository.save(domain);
        return SavedEventMapper.toDto(SavedEventEntityMapper.toEntity(saved));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public void deleteByUserIdAndEventId(UUID userId, UUID eventId) {
        SavedEvent saved = repository.findByUserIdAndEventId(userId, eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Saved event not found"));
        repository.delete(saved);
    }
}
