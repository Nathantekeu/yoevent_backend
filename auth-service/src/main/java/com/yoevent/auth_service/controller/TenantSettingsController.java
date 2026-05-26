package com.yoevent.auth_service.controller;

import com.yoevent.auth_service.dto.TenantSettingsRequest;
import com.yoevent.auth_service.dto.TenantSettingsResponse;
import com.yoevent.auth_service.service.TenantSettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenantsettingss")
@RequiredArgsConstructor
public class TenantSettingsController {

    private final TenantSettingsService service;

    @GetMapping
    public ResponseEntity<List<TenantSettingsResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TenantSettingsResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/domain/{domain}")
    public ResponseEntity<TenantSettingsResponse> getByDomain(@PathVariable String domain) {
        return ResponseEntity.ok(service.findByCustomDomain(domain));
    }

    @PostMapping
    public ResponseEntity<TenantSettingsResponse> create(@RequestBody TenantSettingsRequest request) {
        return new ResponseEntity<>(service.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TenantSettingsResponse> update(@PathVariable UUID id, @RequestBody TenantSettingsRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
