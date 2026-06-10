package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.SessionSpeaker;
import com.yoevent.event_service.domain.port.out.SessionSpeakerRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.SessionSpeakerEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.SessionSpeakerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaSessionSpeakerRepositoryAdapter implements SessionSpeakerRepositoryPort {

    private final SessionSpeakerRepository repository;

    @Override
    public Optional<SessionSpeaker> findById(UUID id) {
        return repository.findById(id).map(SessionSpeakerEntityMapper::toDomain);
    }

    @Override
    public List<SessionSpeaker> findAll() {
        return repository.findAll().stream().map(SessionSpeakerEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public SessionSpeaker save(SessionSpeaker entity) {
        return SessionSpeakerEntityMapper.toDomain(repository.save(SessionSpeakerEntityMapper.toEntity(entity)));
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
