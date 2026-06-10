package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.EventType;
import com.yoevent.event_service.domain.port.out.EventTypeRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.EventTypeEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaEventTypeRepositoryAdapter implements EventTypeRepositoryPort {

    private final EventTypeRepository repository;

    @Override
    public Optional<EventType> findById(UUID id) {
        return repository.findById(id).map(EventTypeEntityMapper::toDomain);
    }

    @Override
    public List<EventType> findAll() {
        return repository.findAll().stream().map(EventTypeEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public EventType save(EventType entity) {
        return EventTypeEntityMapper.toDomain(repository.save(EventTypeEntityMapper.toEntity(entity)));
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
