package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.EventParticipant;
import com.yoevent.event_service.domain.port.out.EventParticipantRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.EventParticipantEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventParticipantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component("eventJpaEventParticipantRepositoryAdapter")
@RequiredArgsConstructor
public class JpaEventParticipantRepositoryAdapter implements EventParticipantRepositoryPort {

    private final EventParticipantRepository repository;

    @Override
    public Optional<EventParticipant> findById(UUID id) {
        return repository.findById(id).map(EventParticipantEntityMapper::toDomain);
    }

    @Override
    public List<EventParticipant> findAll() {
        return repository.findAll().stream().map(EventParticipantEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<EventParticipant> findByEventId(UUID eventId) {
        return repository.findByEventEventId(eventId).stream().map(EventParticipantEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<EventParticipant> findByEventIdAndRoleName(UUID eventId, String roleName) {
        return repository.findByEventEventIdAndRoleName(eventId, roleName).stream().map(EventParticipantEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Optional<EventParticipant> findByEventIdAndPersonIdAndRoleId(UUID eventId, UUID personId, UUID roleId) {
        return repository.findByEventEventIdAndPersonIdAndRoleId(eventId, personId, roleId).map(EventParticipantEntityMapper::toDomain);
    }

    @Override
    public EventParticipant save(EventParticipant entity) {
        return EventParticipantEntityMapper.toDomain(repository.save(EventParticipantEntityMapper.toEntity(entity)));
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
