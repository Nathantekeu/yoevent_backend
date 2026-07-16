package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.domain.port.in.RoleUseCase;
import com.yoevent.event_service.infrastructure.web.dto.RoleRequest;
import com.yoevent.event_service.infrastructure.web.dto.RoleResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController("eventRoleController")
@RequestMapping("/api/v1/event-roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleUseCase service;

    @GetMapping
    public ResponseEntity<List<RoleResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<List<RoleResponse>> getByTenant(@PathVariable UUID tenantId) {
        return ResponseEntity.ok(service.findByTenantId(tenantId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoleResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<RoleResponse> create(@RequestBody RoleRequest request) {
        return new ResponseEntity<>(service.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RoleResponse> update(@PathVariable UUID id, @RequestBody RoleRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
