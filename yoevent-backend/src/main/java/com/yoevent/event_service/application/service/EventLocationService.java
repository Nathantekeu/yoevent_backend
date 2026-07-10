package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantGuard;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.model.EventLocation;
import com.yoevent.event_service.domain.port.in.EventLocationUseCase;
import com.yoevent.event_service.domain.port.out.EventLocationRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.EventLocationEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.EventLocationRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventLocationResponse;
import com.yoevent.event_service.infrastructure.web.dto.GeoSearchResult;
import com.yoevent.event_service.infrastructure.web.mapper.EventLocationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventLocationService implements EventLocationUseCase {

    private final EventLocationRepositoryPort repository;

    @Override
    public List<EventLocationResponse> findAll() {
        return repository.findAll().stream()
                .map(location -> EventLocationMapper.toDto(EventLocationEntityMapper.toEntity(location)))
                .collect(Collectors.toList());
    }

    @Override
    public EventLocationResponse findById(UUID id) {
        return repository.findById(id)
                .map(location -> EventLocationMapper.toDto(EventLocationEntityMapper.toEntity(location)))
                .orElseThrow(() -> new ResourceNotFoundException("EventLocation not found with id: " + id));
    }

    @Override
    public EventLocationResponse save(EventLocationRequest request) {
        var domain = EventLocationEntityMapper.toDomain(EventLocationMapper.toEntity(request));
        String tid = TenantContext.getTenantId();
        if (tid != null && !tid.isBlank()) domain.setTenantId(java.util.UUID.fromString(tid));
        var saved = repository.save(domain);
        syncGeoPointIfNeeded(saved);
        return EventLocationMapper.toDto(EventLocationEntityMapper.toEntity(saved));
    }

    @Override
    public EventLocationResponse update(UUID id, EventLocationRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventLocation not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        var domain = EventLocationEntityMapper.toDomain(EventLocationMapper.toEntity(request));
        domain.setLocationId(id);
        String tid = TenantContext.getTenantId();
        if (tid != null && !tid.isBlank()) domain.setTenantId(java.util.UUID.fromString(tid));
        var saved = repository.save(domain);
        syncGeoPointIfNeeded(saved);
        return EventLocationMapper.toDto(EventLocationEntityMapper.toEntity(saved));
    }

    @Override
    public void deleteById(UUID id) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventLocation not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        repository.deleteById(id);
    }

    @Override
    public List<GeoSearchResult> searchNearby(double lat, double lon, double radiusKm) {
        double radiusMeters = radiusKm * 1000.0;
        return repository.findWithinRadius(lat, lon, radiusMeters).stream()
                .map(location -> {
                    double distKm = haversineKm(lat, lon,
                            location.getLatitude() != null ? location.getLatitude() : 0,
                            location.getLongitude() != null ? location.getLongitude() : 0);
                    return GeoSearchResult.builder()
                            .locationId(location.getLocationId())
                            .eventId(location.getEvent() != null ? location.getEvent().getEventId() : null)
                            .venueName(location.getVenueName())
                            .address(location.getAddress())
                            .city(location.getCity())
                            .country(location.getCountry())
                            .latitude(location.getLatitude())
                            .longitude(location.getLongitude())
                            .distanceKm(Math.round(distKm * 100.0) / 100.0)
                            .build();
                })
                .collect(Collectors.toList());
    }

    private void syncGeoPointIfNeeded(EventLocation location) {
        if (location.getLocationId() != null
                && location.getLatitude() != null
                && location.getLongitude() != null) {
            repository.syncGeoPoint(
                    location.getLocationId(),
                    location.getLatitude(),
                    location.getLongitude());
        }
    }

    private static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        final double earthRadiusKm = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return earthRadiusKm * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
