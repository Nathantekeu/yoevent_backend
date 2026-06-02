package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.infrastructure.web.dto.SessionAttendeeRequest;
import com.yoevent.event_service.infrastructure.web.dto.SessionAttendeeResponse;
import com.yoevent.event_service.application.service.SessionAttendeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;



@RestController
@RequestMapping("/api/v1/sessionattendees")
@RequiredArgsConstructor
public class SessionAttendeeController {

    private final SessionAttendeeService service;

    @GetMapping
    public ResponseEntity<List<SessionAttendeeResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SessionAttendeeResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<SessionAttendeeResponse> create(@RequestBody SessionAttendeeRequest request) {
        return new ResponseEntity<>(service.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SessionAttendeeResponse> update(@PathVariable UUID id, @RequestBody SessionAttendeeRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}