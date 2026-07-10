package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.Event;
import com.yoevent.event_service.domain.port.out.EventRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.EventEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaEventRepositoryAdapter implements EventRepositoryPort {

    private final EventRepository repository;

    @Override
    public Optional<Event> findById(UUID id) {
        return repository.findById(id).map(EventEntityMapper::toDomain);
    }

    @Override
    public List<Event> findAll() {
        return repository.findAll().stream().map(EventEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Page<Event> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(EventEntityMapper::toDomain);
    }

    @Override
    public Event save(Event entity) {
        return EventEntityMapper.toDomain(repository.save(EventEntityMapper.toEntity(entity)));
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
    public List<Event> findByTenantId(UUID tenantId) {
        return repository.findByTenantId(tenantId).stream()
                .map(EventEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public long countByTenantId(UUID tenantId) {
        return repository.countByTenantId(tenantId);
    }
}
