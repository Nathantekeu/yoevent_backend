package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.Room;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoomRepositoryPort {
    Optional<Room> findById(UUID id);
    List<Room> findAll();
    List<Room> findByEventId(UUID eventId);
    List<Room> findByLocationId(UUID locationId);
    Room save(Room entity);
    void deleteById(UUID id);
    boolean existsById(UUID id);
}
