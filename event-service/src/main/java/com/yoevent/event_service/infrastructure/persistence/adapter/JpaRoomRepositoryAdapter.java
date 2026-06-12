package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.Room;
import com.yoevent.event_service.domain.port.out.RoomRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.RoomEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaRoomRepositoryAdapter implements RoomRepositoryPort {

    private final RoomRepository repository;

    @Override
    public Optional<Room> findById(UUID id) {
        return repository.findById(id).map(RoomEntityMapper::toDomain);
    }

    @Override
    public List<Room> findAll() {
        return repository.findAll().stream().map(RoomEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Room> findByEventId(UUID eventId) {
        return repository.findByEventEventId(eventId).stream().map(RoomEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Room> findByLocationId(UUID locationId) {
        return repository.findByLocationId(locationId).stream().map(RoomEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Room save(Room entity) {
        return RoomEntityMapper.toDomain(repository.save(RoomEntityMapper.toEntity(entity)));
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
