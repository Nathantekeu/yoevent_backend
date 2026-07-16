package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.domain.port.in.AssignmentUseCase;
import com.yoevent.event_service.infrastructure.web.dto.AssignmentRequest;
import com.yoevent.event_service.infrastructure.web.dto.AssignmentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController("eventAssignmentController")
@RequestMapping("/api/v1/assignments")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentUseCase service;

    @GetMapping
    public ResponseEntity<List<AssignmentResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<AssignmentResponse>> getByEvent(@PathVariable UUID eventId) {
        return ResponseEntity.ok(service.findByEventId(eventId));
    }

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<List<AssignmentResponse>> getBySession(@PathVariable UUID sessionId) {
        return ResponseEntity.ok(service.findBySessionId(sessionId));
    }

    @GetMapping("/location/{locationId}")
    public ResponseEntity<List<AssignmentResponse>> getByLocation(@PathVariable UUID locationId) {
        return ResponseEntity.ok(service.findByLocationId(locationId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AssignmentResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<AssignmentResponse> create(@RequestBody AssignmentRequest request) {
        return new ResponseEntity<>(service.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AssignmentResponse> update(@PathVariable UUID id, @RequestBody AssignmentRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
