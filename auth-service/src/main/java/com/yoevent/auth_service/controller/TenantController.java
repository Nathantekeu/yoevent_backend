package com.yoevent.auth_service.controller;

import com.yoevent.auth_service.dto.TenantRequest;
import com.yoevent.auth_service.dto.TenantResponse;
import com.yoevent.auth_service.service.TenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenants")
@RequiredArgsConstructor
public class TenantController {

    private final TenantService service;

    @GetMapping
    public ResponseEntity<List<TenantResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TenantResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<TenantResponse> create(@RequestBody TenantRequest request) {
        return new ResponseEntity<>(service.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TenantResponse> update(@PathVariable UUID id, @RequestBody TenantRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    /** Upgrade an individual tenant to an organisation type. */
    @PatchMapping("/{id}/upgrade-to-organization")
    public ResponseEntity<TenantResponse> upgradeToOrganization(@PathVariable UUID id) {
        return ResponseEntity.ok(service.upgradeToOrganization(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
