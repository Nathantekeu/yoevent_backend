package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.infrastructure.web.dto.SessionSpeakerRequest;
import com.yoevent.event_service.infrastructure.web.dto.SessionSpeakerResponse;
import com.yoevent.event_service.application.service.SessionSpeakerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;



@RestController
@RequestMapping("/api/v1/sessionspeakers")
@RequiredArgsConstructor
public class SessionSpeakerController {

    private final SessionSpeakerService service;

    @GetMapping
    public ResponseEntity<List<SessionSpeakerResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SessionSpeakerResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<SessionSpeakerResponse> create(@RequestBody SessionSpeakerRequest request) {
        return new ResponseEntity<>(service.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SessionSpeakerResponse> update(@PathVariable UUID id, @RequestBody SessionSpeakerRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}