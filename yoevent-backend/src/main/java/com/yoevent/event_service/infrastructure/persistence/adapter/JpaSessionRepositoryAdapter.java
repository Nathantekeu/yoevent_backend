package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.Session;
import com.yoevent.event_service.domain.port.out.SessionRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.SessionEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.SessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaSessionRepositoryAdapter implements SessionRepositoryPort {

    private final SessionRepository repository;

    @Override
    public Optional<Session> findById(UUID id) {
        return repository.findById(id).map(SessionEntityMapper::toDomain);
    }

    @Override
    public List<Session> findAll() {
        return repository.findAll().stream().map(SessionEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Session save(Session entity) {
        return SessionEntityMapper.toDomain(repository.save(SessionEntityMapper.toEntity(entity)));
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
    public List<Session> findByLocationId(UUID locationId) {
        return repository.findByLocationId(locationId).stream()
                .map(SessionEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Session> findByTrackId(UUID trackId) {
        return repository.findByTrackTrackId(trackId).stream()
                .map(SessionEntityMapper::toDomain)
                .collect(Collectors.toList());
    }
}
