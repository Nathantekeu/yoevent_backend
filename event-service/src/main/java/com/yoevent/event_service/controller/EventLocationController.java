package com.yoevent.event_service.controller;

import com.yoevent.event_service.dto.EventLocationRequest;
import com.yoevent.event_service.dto.EventLocationResponse;
import com.yoevent.event_service.service.EventLocationService;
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

    private final EventLocationService service;

    @GetMapping
    public ResponseEntity<List<EventLocationResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventLocationResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<EventLocationResponse> create(@RequestBody EventLocationRequest request) {
        return new ResponseEntity<>(service.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventLocationResponse> update(@PathVariable UUID id, @RequestBody EventLocationRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
