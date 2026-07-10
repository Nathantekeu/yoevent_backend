package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.EventSection;
import com.yoevent.event_service.domain.port.out.EventSectionRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.EventSectionEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventSectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaEventSectionRepositoryAdapter implements EventSectionRepositoryPort {

    private final EventSectionRepository repository;

    @Override
    public Optional<EventSection> findById(UUID id) {
        return repository.findById(id).map(EventSectionEntityMapper::toDomain);
    }

    @Override
    public List<EventSection> findAll() {
        return repository.findAll().stream().map(EventSectionEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public EventSection save(EventSection entity) {
        return EventSectionEntityMapper.toDomain(repository.save(EventSectionEntityMapper.toEntity(entity)));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    @Override
    public List<EventSection> findByEventId(UUID eventId) {
        return repository.findByEvent_EventId(eventId).stream()
                .map(EventSectionEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<EventSection> findByEventIds(java.util.Collection<UUID> eventIds) {
        if (eventIds == null || eventIds.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return repository.findByEvent_EventIdIn(eventIds).stream()
                .map(EventSectionEntityMapper::toDomain)
                .collect(Collectors.toList());
    }
}
