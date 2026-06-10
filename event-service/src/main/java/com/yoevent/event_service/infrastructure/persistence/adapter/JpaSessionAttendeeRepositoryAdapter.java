package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.SessionAttendee;
import com.yoevent.event_service.domain.port.out.SessionAttendeeRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.SessionAttendeeEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.SessionAttendeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaSessionAttendeeRepositoryAdapter implements SessionAttendeeRepositoryPort {

    private final SessionAttendeeRepository repository;

    @Override
    public Optional<SessionAttendee> findById(UUID id) {
        return repository.findById(id).map(SessionAttendeeEntityMapper::toDomain);
    }

    @Override
    public List<SessionAttendee> findAll() {
        return repository.findAll().stream().map(SessionAttendeeEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public SessionAttendee save(SessionAttendee entity) {
        return SessionAttendeeEntityMapper.toDomain(repository.save(SessionAttendeeEntityMapper.toEntity(entity)));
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
