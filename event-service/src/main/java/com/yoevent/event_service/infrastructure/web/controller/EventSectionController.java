package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.domain.port.in.EventSectionUseCase;
import com.yoevent.event_service.infrastructure.web.dto.EventSectionRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventSectionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/event-sections")
@RequiredArgsConstructor
public class EventSectionController {

    private final EventSectionUseCase eventSectionUseCase;

    @GetMapping
    public ResponseEntity<List<EventSectionResponse>> getAll() {
        return ResponseEntity.ok(eventSectionUseCase.findAll());
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<EventSectionResponse>> getByEventId(@PathVariable UUID eventId) {
        return ResponseEntity.ok(eventSectionUseCase.findByEventId(eventId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventSectionResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(eventSectionUseCase.findById(id));
    }

    @PostMapping
    public ResponseEntity<EventSectionResponse> create(@RequestBody EventSectionRequest request) {
        return new ResponseEntity<>(eventSectionUseCase.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventSectionResponse> update(
            @PathVariable UUID id,
            @RequestBody EventSectionRequest request) {
        return ResponseEntity.ok(eventSectionUseCase.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        eventSectionUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
