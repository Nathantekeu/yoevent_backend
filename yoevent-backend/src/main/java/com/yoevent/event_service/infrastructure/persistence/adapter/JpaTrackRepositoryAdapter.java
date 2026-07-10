package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.Track;
import com.yoevent.event_service.domain.port.out.TrackRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.TrackEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.TrackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaTrackRepositoryAdapter implements TrackRepositoryPort {

    private final TrackRepository repository;

    @Override
    public Optional<Track> findById(UUID id) {
        return repository.findById(id).map(TrackEntityMapper::toDomain);
    }

    @Override
    public List<Track> findAll() {
        return repository.findAll().stream().map(TrackEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Track save(Track entity) {
        return TrackEntityMapper.toDomain(repository.save(TrackEntityMapper.toEntity(entity)));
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
    public List<Track> findByLocationId(UUID locationId) {
        return repository.findByLocationId(locationId).stream()
                .map(TrackEntityMapper::toDomain)
                .collect(Collectors.toList());
    }
}
