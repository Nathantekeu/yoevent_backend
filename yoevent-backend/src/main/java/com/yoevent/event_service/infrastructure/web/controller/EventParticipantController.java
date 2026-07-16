package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.domain.port.in.EventParticipantUseCase;
import com.yoevent.event_service.infrastructure.web.dto.EventParticipantRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventParticipantResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController("eventParticipantController")
@RequestMapping("/api/v1/event-participants")
@RequiredArgsConstructor
public class EventParticipantController {

    private final EventParticipantUseCase service;

    @GetMapping
    public ResponseEntity<List<EventParticipantResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<EventParticipantResponse>> getByEvent(@PathVariable UUID eventId) {
        return ResponseEntity.ok(service.findByEventId(eventId));
    }

    @GetMapping("/event/{eventId}/role/{roleName}")
    public ResponseEntity<List<EventParticipantResponse>> getByEventAndRole(@PathVariable UUID eventId, @PathVariable String roleName) {
        return ResponseEntity.ok(service.findByEventIdAndRoleName(eventId, roleName));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventParticipantResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<EventParticipantResponse> create(@RequestBody EventParticipantRequest request) {
        return new ResponseEntity<>(service.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventParticipantResponse> update(@PathVariable UUID id, @RequestBody EventParticipantRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
