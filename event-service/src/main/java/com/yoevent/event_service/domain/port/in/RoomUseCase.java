package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.RoomRequest;
import com.yoevent.event_service.infrastructure.web.dto.RoomResponse;
import java.util.List;
import java.util.UUID;

public interface RoomUseCase {
    List<RoomResponse> findAll();
    List<RoomResponse> findByEventId(UUID eventId);
    List<RoomResponse> findByLocationId(UUID locationId);
    RoomResponse findById(UUID id);
    RoomResponse save(RoomRequest request);
    RoomResponse update(UUID id, RoomRequest request);
    void deleteById(UUID id);
}
