package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.EventResource;
import com.yoevent.event_service.domain.port.out.EventResourceRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.EventResourceEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventResourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaEventResourceRepositoryAdapter implements EventResourceRepositoryPort {

    private final EventResourceRepository repository;

    @Override
    public Optional<EventResource> findById(UUID id) {
        return repository.findById(id).map(EventResourceEntityMapper::toDomain);
    }

    @Override
    public List<EventResource> findAll() {
        return repository.findAll().stream().map(EventResourceEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<EventResource> findByEventId(UUID eventId) {
        return repository.findByEventEventId(eventId).stream().map(EventResourceEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public EventResource save(EventResource entity) {
        return EventResourceEntityMapper.toDomain(repository.save(EventResourceEntityMapper.toEntity(entity)));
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
    public List<EventResource> findByLocationId(UUID locationId) {
        return repository.findByLocationId(locationId).stream()
                .map(EventResourceEntityMapper::toDomain)
                .collect(Collectors.toList());
    }
}
