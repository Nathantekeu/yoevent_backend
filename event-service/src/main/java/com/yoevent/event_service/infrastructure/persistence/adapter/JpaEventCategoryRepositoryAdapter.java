package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.EventCategory;
import com.yoevent.event_service.domain.port.out.EventCategoryRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.EventCategoryEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaEventCategoryRepositoryAdapter implements EventCategoryRepositoryPort {

    private final EventCategoryRepository repository;

    @Override
    public Optional<EventCategory> findById(UUID id) {
        return repository.findById(id).map(EventCategoryEntityMapper::toDomain);
    }

    @Override
    public List<EventCategory> findAll() {
        return repository.findAll().stream().map(EventCategoryEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public EventCategory save(EventCategory entity) {
        return EventCategoryEntityMapper.toDomain(repository.save(EventCategoryEntityMapper.toEntity(entity)));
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
