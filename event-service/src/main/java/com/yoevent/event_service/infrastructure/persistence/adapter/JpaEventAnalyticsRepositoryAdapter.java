package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.EventAnalytics;
import com.yoevent.event_service.domain.port.out.EventAnalyticsRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.EventAnalyticsEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventAnalyticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaEventAnalyticsRepositoryAdapter implements EventAnalyticsRepositoryPort {

    private final EventAnalyticsRepository repository;

    @Override
    public Optional<EventAnalytics> findById(UUID id) {
        return repository.findById(id).map(EventAnalyticsEntityMapper::toDomain);
    }

    @Override
    public List<EventAnalytics> findAll() {
        return repository.findAll().stream().map(EventAnalyticsEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public EventAnalytics save(EventAnalytics entity) {
        return EventAnalyticsEntityMapper.toDomain(repository.save(EventAnalyticsEntityMapper.toEntity(entity)));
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
