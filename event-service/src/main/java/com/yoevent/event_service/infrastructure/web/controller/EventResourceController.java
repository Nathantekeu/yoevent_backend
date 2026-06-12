package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.domain.port.in.EventResourceUseCase;
import com.yoevent.event_service.infrastructure.web.dto.EventResourceRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventResourceResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/resources")
@RequiredArgsConstructor
public class EventResourceController {

    private final EventResourceUseCase service;

    @GetMapping
    public ResponseEntity<List<EventResourceResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<EventResourceResponse>> getByEvent(@PathVariable UUID eventId) {
        return ResponseEntity.ok(service.findByEventId(eventId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventResourceResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<EventResourceResponse> create(@RequestBody EventResourceRequest request) {
        return new ResponseEntity<>(service.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventResourceResponse> update(@PathVariable UUID id, @RequestBody EventResourceRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @GetMapping("/location/{locationId}")
    public ResponseEntity<List<EventResourceResponse>> getByLocation(@PathVariable UUID locationId) {
        return ResponseEntity.ok(service.findByLocationId(locationId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
