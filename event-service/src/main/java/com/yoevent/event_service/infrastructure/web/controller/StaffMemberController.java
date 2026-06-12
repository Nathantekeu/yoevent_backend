package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.domain.port.in.StaffMemberUseCase;
import com.yoevent.event_service.infrastructure.web.dto.StaffMemberRequest;
import com.yoevent.event_service.infrastructure.web.dto.StaffMemberResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/staff")
@RequiredArgsConstructor
public class StaffMemberController {

    private final StaffMemberUseCase service;

    @GetMapping
    public ResponseEntity<List<StaffMemberResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<StaffMemberResponse>> getByEvent(@PathVariable UUID eventId) {
        return ResponseEntity.ok(service.findByEventId(eventId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StaffMemberResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<StaffMemberResponse> create(@RequestBody StaffMemberRequest request) {
        return new ResponseEntity<>(service.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StaffMemberResponse> update(@PathVariable UUID id, @RequestBody StaffMemberRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @PatchMapping("/{id}/checkin")
    public ResponseEntity<StaffMemberResponse> checkIn(@PathVariable UUID id) {
        return ResponseEntity.ok(service.checkIn(id));
    }

    @GetMapping("/location/{locationId}")
    public ResponseEntity<List<StaffMemberResponse>> getByLocation(@PathVariable UUID locationId) {
        return ResponseEntity.ok(service.findByLocationId(locationId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
