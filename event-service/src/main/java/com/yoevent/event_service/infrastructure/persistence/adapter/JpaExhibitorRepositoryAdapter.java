package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.Exhibitor;
import com.yoevent.event_service.domain.port.out.ExhibitorRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.ExhibitorEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.ExhibitorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaExhibitorRepositoryAdapter implements ExhibitorRepositoryPort {

    private final ExhibitorRepository repository;

    @Override
    public Optional<Exhibitor> findById(UUID id) {
        return repository.findById(id).map(ExhibitorEntityMapper::toDomain);
    }

    @Override
    public List<Exhibitor> findAll() {
        return repository.findAll().stream().map(ExhibitorEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Exhibitor save(Exhibitor entity) {
        return ExhibitorEntityMapper.toDomain(repository.save(ExhibitorEntityMapper.toEntity(entity)));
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
    public List<Exhibitor> findByLocationId(UUID locationId) {
        return repository.findByLocationId(locationId).stream()
                .map(ExhibitorEntityMapper::toDomain)
                .collect(Collectors.toList());
    }
}
