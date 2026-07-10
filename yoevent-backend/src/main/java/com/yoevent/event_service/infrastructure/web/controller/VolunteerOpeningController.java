package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.domain.port.in.VolunteerOpeningUseCase;
import com.yoevent.event_service.infrastructure.web.dto.VolunteerOpeningRequest;
import com.yoevent.event_service.infrastructure.web.dto.VolunteerOpeningResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/volunteer-openings")
@RequiredArgsConstructor
public class VolunteerOpeningController {

    private final VolunteerOpeningUseCase service;

    @GetMapping
    public ResponseEntity<List<VolunteerOpeningResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VolunteerOpeningResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<VolunteerOpeningResponse> create(@RequestBody VolunteerOpeningRequest request) {
        return new ResponseEntity<>(service.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<VolunteerOpeningResponse> update(@PathVariable UUID id, @RequestBody VolunteerOpeningRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
