package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.TrackRequest;
import com.yoevent.event_service.infrastructure.web.dto.TrackResponse;
import java.util.List;
import java.util.UUID;

public interface TrackUseCase {
    List<TrackResponse> findAll();
    TrackResponse findById(UUID id);
    TrackResponse save(TrackRequest request);
    TrackResponse update(UUID id, TrackRequest request);
    void deleteById(UUID id);
    List<TrackResponse> findByLocationId(UUID locationId);
}
