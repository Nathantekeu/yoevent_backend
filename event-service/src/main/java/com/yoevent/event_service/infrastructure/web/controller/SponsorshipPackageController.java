package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.infrastructure.web.dto.SponsorshipPackageRequest;
import com.yoevent.event_service.infrastructure.web.dto.SponsorshipPackageResponse;
import com.yoevent.event_service.application.service.SponsorshipPackageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;



@RestController
@RequestMapping("/api/v1/sponsorshippackages")
@RequiredArgsConstructor
public class SponsorshipPackageController {

    private final SponsorshipPackageService service;

    @GetMapping
    public ResponseEntity<List<SponsorshipPackageResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SponsorshipPackageResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<SponsorshipPackageResponse> create(@RequestBody SponsorshipPackageRequest request) {
        return new ResponseEntity<>(service.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SponsorshipPackageResponse> update(@PathVariable UUID id, @RequestBody SponsorshipPackageRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}