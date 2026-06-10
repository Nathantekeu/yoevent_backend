package com.yoevent.notification_service.infrastructure.web.controller;

import com.yoevent.notification_service.domain.port.in.AuditLogUseCase;
import com.yoevent.notification_service.infrastructure.web.dto.AuditLogRequest;
import com.yoevent.notification_service.infrastructure.web.dto.AuditLogResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auditlogs")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditLogUseCase auditLogUseCase;

    @GetMapping
    public ResponseEntity<List<AuditLogResponse>> getAll() {
        return ResponseEntity.ok(auditLogUseCase.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AuditLogResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(auditLogUseCase.findById(id));
    }

    @PostMapping
    public ResponseEntity<AuditLogResponse> create(@RequestBody AuditLogRequest request) {
        return new ResponseEntity<>(auditLogUseCase.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AuditLogResponse> update(@PathVariable UUID id, @RequestBody AuditLogRequest request) {
        return ResponseEntity.ok(auditLogUseCase.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        auditLogUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
