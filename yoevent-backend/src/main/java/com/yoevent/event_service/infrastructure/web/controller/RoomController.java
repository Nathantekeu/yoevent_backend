package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.domain.port.in.RoomUseCase;
import com.yoevent.event_service.infrastructure.web.dto.RoomRequest;
import com.yoevent.event_service.infrastructure.web.dto.RoomResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomUseCase service;

    @GetMapping
    public ResponseEntity<List<RoomResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<RoomResponse>> getByEvent(@PathVariable UUID eventId) {
        return ResponseEntity.ok(service.findByEventId(eventId));
    }

    @GetMapping("/location/{locationId}")
    public ResponseEntity<List<RoomResponse>> getByLocation(@PathVariable UUID locationId) {
        return ResponseEntity.ok(service.findByLocationId(locationId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoomResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<RoomResponse> create(@RequestBody RoomRequest request) {
        return new ResponseEntity<>(service.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RoomResponse> update(@PathVariable UUID id, @RequestBody RoomRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
