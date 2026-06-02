package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.infrastructure.persistence.entity.EventLocation;
import com.yoevent.event_service.infrastructure.persistence.repository.EventLocationRepository;
import com.yoevent.event_service.infrastructure.web.dto.EventLocationRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventLocationResponse;
import com.yoevent.event_service.infrastructure.web.dto.GeoSearchResult;
import com.yoevent.event_service.application.service.EventLocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/v1/eventlocations")
@RequiredArgsConstructor
public class EventLocationController {

    private final EventLocationService service;
    private final EventLocationRepository eventLocationRepository;

    @GetMapping
    public ResponseEntity<List<EventLocationResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventLocationResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<EventLocationResponse> create(@RequestBody EventLocationRequest request) {
        return new ResponseEntity<>(service.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventLocationResponse> update(
            @PathVariable UUID id,
            @RequestBody EventLocationRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Geo-search: find event locations within a given radius.
     *
     * <pre>GET /api/v1/eventlocations/search/nearby?lat=3.848&lon=11.502&radiusKm=10</pre>
     *
     * @param lat      WGS-84 latitude of the search origin
     * @param lon      WGS-84 longitude of the search origin
     * @param radiusKm search radius in kilometres (default 10 km)
     * @return list of matching locations ordered by ascending distance
     */
    @GetMapping("/search/nearby")
    public ResponseEntity<List<GeoSearchResult>> searchNearby(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "10") double radiusKm) {

        double radiusMeters = radiusKm * 1000.0;
        List<EventLocation> locations = eventLocationRepository.findWithinRadius(lat, lon, radiusMeters);

        List<GeoSearchResult> results = locations.stream()
                .map(loc -> {
                    double distKm = haversineKm(lat, lon,
                            loc.getLatitude() != null ? loc.getLatitude() : 0,
                            loc.getLongitude() != null ? loc.getLongitude() : 0);
                    return GeoSearchResult.builder()
                            .locationId(loc.getLocationId())
                            .eventId(loc.getEvent() != null ? loc.getEvent().getEventId() : null)
                            .venueName(loc.getVenueName())
                            .address(loc.getAddress())
                            .city(loc.getCity())
                            .country(loc.getCountry())
                            .latitude(loc.getLatitude())
                            .longitude(loc.getLongitude())
                            .distanceKm(Math.round(distKm * 100.0) / 100.0)
                            .build();
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(results);
    }

    /**
     * Haversine formula — great-circle distance between two WGS-84 coordinates.
     *
     * @return distance in kilometres
     */
    private static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        final double EARTH_RADIUS_KM = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return EARTH_RADIUS_KM * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}