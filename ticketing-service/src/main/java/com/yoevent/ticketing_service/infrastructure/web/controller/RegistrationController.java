package com.yoevent.ticketing_service.infrastructure.web.controller;

import com.yoevent.ticketing_service.infrastructure.web.dto.RegistrationRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.RegistrationResponse;
import com.yoevent.ticketing_service.application.service.RegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;



@RestController
@RequestMapping("/api/v1/registrations")
@RequiredArgsConstructor
public class RegistrationController {

    private final RegistrationService service;

    @GetMapping
    public ResponseEntity<List<RegistrationResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RegistrationResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    /** All registrations for a tenant — lets the admin see every attendee across all their events. */
    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<List<RegistrationResponse>> getByTenantId(@PathVariable UUID tenantId) {
        return ResponseEntity.ok(service.findByTenantId(tenantId));
    }

    /** All registrations for a user — lets an attendee see every event they've registered for. */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<RegistrationResponse>> getByUserId(@PathVariable UUID userId) {
        return ResponseEntity.ok(service.findByUserId(userId));
    }

    @PostMapping
    public ResponseEntity<RegistrationResponse> create(
            @RequestBody RegistrationRequest request,
            @RequestHeader(value = "X-Plan-Tier", required = false) String planTier) {
        return new ResponseEntity<>(service.save(request, planTier), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RegistrationResponse> update(@PathVariable UUID id, @RequestBody RegistrationRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}