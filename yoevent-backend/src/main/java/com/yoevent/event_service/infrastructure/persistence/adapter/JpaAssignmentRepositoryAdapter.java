package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.Assignment;
import com.yoevent.event_service.domain.port.out.AssignmentRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.AssignmentEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.AssignmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component("eventJpaAssignmentRepositoryAdapter")
@RequiredArgsConstructor
public class JpaAssignmentRepositoryAdapter implements AssignmentRepositoryPort {

    private final AssignmentRepository repository;

    @Override
    public Optional<Assignment> findById(UUID id) {
        return repository.findById(id).map(AssignmentEntityMapper::toDomain);
    }

    @Override
    public List<Assignment> findAll() {
        return repository.findAll().stream().map(AssignmentEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Assignment> findByEventId(UUID eventId) {
        return repository.findByEventParticipantEventEventId(eventId).stream().map(AssignmentEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Assignment> findBySessionId(UUID sessionId) {
        return repository.findBySessionSessionId(sessionId).stream().map(AssignmentEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Assignment> findByLocationId(UUID locationId) {
        return repository.findByLocationRoomId(locationId).stream().map(AssignmentEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Assignment save(Assignment entity) {
        return AssignmentEntityMapper.toDomain(repository.save(AssignmentEntityMapper.toEntity(entity)));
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
