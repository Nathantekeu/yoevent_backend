package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.domain.port.in.CertificateUseCase;
import com.yoevent.event_service.infrastructure.web.dto.CertificateRequest;
import com.yoevent.event_service.infrastructure.web.dto.CertificateResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/certificates")
@RequiredArgsConstructor
public class CertificateController {

    private final CertificateUseCase service;

    @GetMapping
    public ResponseEntity<List<CertificateResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<CertificateResponse>> getByEvent(@PathVariable UUID eventId) {
        return ResponseEntity.ok(service.findByEventId(eventId));
    }

    @GetMapping("/attendee/{attendeeId}")
    public ResponseEntity<List<CertificateResponse>> getByAttendee(@PathVariable UUID attendeeId) {
        return ResponseEntity.ok(service.findByAttendeeId(attendeeId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CertificateResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<CertificateResponse> issue(@RequestBody CertificateRequest request) {
        return new ResponseEntity<>(service.issue(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CertificateResponse> update(@PathVariable UUID id, @RequestBody CertificateRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @PatchMapping("/{id}/revoke")
    public ResponseEntity<Void> revoke(@PathVariable UUID id) {
        service.revoke(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
