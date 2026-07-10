package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.EventLocationRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventLocationResponse;
import com.yoevent.event_service.infrastructure.web.dto.GeoSearchResult;
import java.util.List;
import java.util.UUID;

public interface EventLocationUseCase {
    List<EventLocationResponse> findAll();
    EventLocationResponse findById(UUID id);
    EventLocationResponse save(EventLocationRequest request);
    EventLocationResponse update(UUID id, EventLocationRequest request);
    void deleteById(UUID id);
    List<GeoSearchResult> searchNearby(double lat, double lon, double radiusKm);
}
