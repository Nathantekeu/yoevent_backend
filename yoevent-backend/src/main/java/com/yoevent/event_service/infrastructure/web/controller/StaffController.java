package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.application.service.StaffService;
import com.yoevent.event_service.infrastructure.web.dto.StaffResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/staff")
@RequiredArgsConstructor
public class StaffController {

    private final StaffService service;

    @GetMapping
    public ResponseEntity<List<StaffResponse>> getAll() {
        return ResponseEntity.ok(service.findAllStaff());
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<StaffResponse>> getByEvent(@PathVariable UUID eventId) {
        return ResponseEntity.ok(service.findStaffByEvent(eventId));
    }
}
