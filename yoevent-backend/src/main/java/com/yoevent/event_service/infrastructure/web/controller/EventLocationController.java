package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.domain.port.in.EventLocationUseCase;
import com.yoevent.event_service.infrastructure.web.dto.EventLocationRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventLocationResponse;
import com.yoevent.event_service.infrastructure.web.dto.GeoSearchResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/eventlocations")
@RequiredArgsConstructor
public class EventLocationController {

    private final EventLocationUseCase eventLocationUseCase;

    @GetMapping
    public ResponseEntity<List<EventLocationResponse>> getAll() {
        return ResponseEntity.ok(eventLocationUseCase.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventLocationResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(eventLocationUseCase.findById(id));
    }

    @PostMapping
    public ResponseEntity<EventLocationResponse> create(@RequestBody EventLocationRequest request) {
        return new ResponseEntity<>(eventLocationUseCase.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventLocationResponse> update(
            @PathVariable UUID id,
            @RequestBody EventLocationRequest request) {
        return ResponseEntity.ok(eventLocationUseCase.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        eventLocationUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search/nearby")
    public ResponseEntity<List<GeoSearchResult>> searchNearby(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "10") double radiusKm) {
        return ResponseEntity.ok(eventLocationUseCase.searchNearby(lat, lon, radiusKm));
    }
}
