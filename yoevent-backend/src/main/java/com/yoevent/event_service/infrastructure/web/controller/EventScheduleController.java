package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.infrastructure.web.dto.EventScheduleRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventScheduleResponse;
import com.yoevent.event_service.domain.port.in.EventScheduleUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;



@RestController
@RequestMapping("/api/v1/eventschedules")
@RequiredArgsConstructor
public class EventScheduleController {

    private final EventScheduleUseCase service;

    @GetMapping
    public ResponseEntity<List<EventScheduleResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventScheduleResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<EventScheduleResponse> create(@RequestBody EventScheduleRequest request) {
        return new ResponseEntity<>(service.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventScheduleResponse> update(@PathVariable UUID id, @RequestBody EventScheduleRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @GetMapping("/location/{locationId}")
    public ResponseEntity<List<EventScheduleResponse>> getByLocation(@PathVariable UUID locationId) {
        return ResponseEntity.ok(service.findByLocationId(locationId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}