package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.infrastructure.web.dto.EventSettingsRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventSettingsResponse;
import com.yoevent.event_service.domain.port.in.EventSettingsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/eventsettingss")
@RequiredArgsConstructor
public class EventSettingsController {

    private final EventSettingsUseCase service;

    @GetMapping
    public ResponseEntity<List<EventSettingsResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventSettingsResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<EventSettingsResponse> getByEventId(@PathVariable UUID eventId) {
        return ResponseEntity.ok(service.findByEventId(eventId));
    }

    @PostMapping
    public ResponseEntity<EventSettingsResponse> create(@RequestBody EventSettingsRequest request) {
        return new ResponseEntity<>(service.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventSettingsResponse> update(@PathVariable UUID id,
            @RequestBody EventSettingsRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}