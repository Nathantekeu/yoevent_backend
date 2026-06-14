package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.EventSchedule;
import com.yoevent.event_service.domain.port.out.EventScheduleRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.EventScheduleEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaEventScheduleRepositoryAdapter implements EventScheduleRepositoryPort {

    private final EventScheduleRepository repository;

    @Override
    public Optional<EventSchedule> findById(UUID id) {
        return repository.findById(id).map(EventScheduleEntityMapper::toDomain);
    }

    @Override
    public List<EventSchedule> findAll() {
        return repository.findAll().stream().map(EventScheduleEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public EventSchedule save(EventSchedule entity) {
        return EventScheduleEntityMapper.toDomain(repository.save(EventScheduleEntityMapper.toEntity(entity)));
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
    public List<EventSchedule> findByEventId(UUID eventId) {
        return repository.findByEvent_EventId(eventId).stream()
                .map(EventScheduleEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<EventSchedule> findByLocationId(UUID locationId) {
        return repository.findByLocationId(locationId).stream()
                .map(EventScheduleEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<EventSchedule> findByEventIds(java.util.Collection<UUID> eventIds) {
        if (eventIds == null || eventIds.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return repository.findByEvent_EventIdIn(eventIds).stream()
                .map(EventScheduleEntityMapper::toDomain)
                .collect(Collectors.toList());
    }
}
