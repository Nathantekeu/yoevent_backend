package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.infrastructure.web.dto.ExhibitorRequest;
import com.yoevent.event_service.infrastructure.web.dto.ExhibitorResponse;
import com.yoevent.event_service.domain.port.in.ExhibitorUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;



@RestController
@RequestMapping("/api/v1/exhibitors")
@RequiredArgsConstructor
public class ExhibitorController {

    private final ExhibitorUseCase service;

    @GetMapping
    public ResponseEntity<List<ExhibitorResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExhibitorResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<ExhibitorResponse> create(@RequestBody ExhibitorRequest request) {
        return new ResponseEntity<>(service.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExhibitorResponse> update(@PathVariable UUID id, @RequestBody ExhibitorRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @GetMapping("/location/{locationId}")
    public ResponseEntity<List<ExhibitorResponse>> getByLocation(@PathVariable UUID locationId) {
        return ResponseEntity.ok(service.findByLocationId(locationId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}