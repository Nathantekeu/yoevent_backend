package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.VolunteerOpening;
import com.yoevent.event_service.domain.port.out.VolunteerOpeningRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.VolunteerOpeningEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.VolunteerOpeningRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaVolunteerOpeningRepositoryAdapter implements VolunteerOpeningRepositoryPort {

    private final VolunteerOpeningRepository repository;

    @Override
    public Optional<VolunteerOpening> findById(UUID id) {
        return repository.findById(id).map(VolunteerOpeningEntityMapper::toDomain);
    }

    @Override
    public List<VolunteerOpening> findAll() {
        return repository.findAll().stream().map(VolunteerOpeningEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public VolunteerOpening save(VolunteerOpening entity) {
        return VolunteerOpeningEntityMapper.toDomain(repository.save(VolunteerOpeningEntityMapper.toEntity(entity)));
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
    public List<VolunteerOpening> findByEventId(UUID eventId) {
        return repository.findByEventEventId(eventId).stream()
                .map(VolunteerOpeningEntityMapper::toDomain)
                .collect(Collectors.toList());
    }
}
