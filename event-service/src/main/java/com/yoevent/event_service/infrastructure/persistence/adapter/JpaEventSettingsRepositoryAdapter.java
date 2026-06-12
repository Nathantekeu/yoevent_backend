package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.EventSettings;
import com.yoevent.event_service.domain.port.out.EventSettingsRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.EventSettingsEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaEventSettingsRepositoryAdapter implements EventSettingsRepositoryPort {

    private final EventSettingsRepository repository;

    @Override
    public Optional<EventSettings> findById(UUID id) {
        return repository.findById(id).map(EventSettingsEntityMapper::toDomain);
    }

    @Override
    public Optional<EventSettings> findByEventId(UUID eventId) {
        return repository.findByEventEventId(eventId).map(EventSettingsEntityMapper::toDomain);
    }

    @Override
    public List<EventSettings> findAll() {
        return repository.findAll().stream().map(EventSettingsEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public EventSettings save(EventSettings entity) {
        return EventSettingsEntityMapper.toDomain(repository.save(EventSettingsEntityMapper.toEntity(entity)));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }
}
