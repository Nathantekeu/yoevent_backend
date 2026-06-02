package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.infrastructure.web.dto.EventAnalyticsRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventAnalyticsResponse;
import com.yoevent.event_service.application.service.EventAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;



@RestController
@RequestMapping("/api/v1/eventanalyticss")
@RequiredArgsConstructor
public class EventAnalyticsController {

    private final EventAnalyticsService service;

    @GetMapping
    public ResponseEntity<List<EventAnalyticsResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventAnalyticsResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<EventAnalyticsResponse> create(@RequestBody EventAnalyticsRequest request) {
        return new ResponseEntity<>(service.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventAnalyticsResponse> update(@PathVariable UUID id, @RequestBody EventAnalyticsRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}