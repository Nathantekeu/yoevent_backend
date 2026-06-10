package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.SavedEvent;
import com.yoevent.event_service.domain.port.out.SavedEventRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.SavedEventEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.SavedEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaSavedEventRepositoryAdapter implements SavedEventRepositoryPort {

    private final SavedEventRepository repository;

    @Override
    public Optional<SavedEvent> findById(UUID id) {
        return repository.findById(id).map(SavedEventEntityMapper::toDomain);
    }

    @Override
    public List<SavedEvent> findAll() {
        return repository.findAll().stream().map(SavedEventEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public SavedEvent save(SavedEvent entity) {
        return SavedEventEntityMapper.toDomain(repository.save(SavedEventEntityMapper.toEntity(entity)));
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
    public List<SavedEvent> findByUserId(UUID userId) {
        return repository.findByUserId(userId).stream()
                .map(SavedEventEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<SavedEvent> findByUserIdAndEventId(UUID userId, UUID eventId) {
        return repository.findByUserIdAndEvent_EventId(userId, eventId)
                .map(SavedEventEntityMapper::toDomain);
    }

    @Override
    public boolean existsByUserIdAndEventId(UUID userId, UUID eventId) {
        return repository.existsByUserIdAndEvent_EventId(userId, eventId);
    }

    @Override
    public void delete(SavedEvent savedEvent) {
        repository.delete(SavedEventEntityMapper.toEntity(savedEvent));
    }
}
