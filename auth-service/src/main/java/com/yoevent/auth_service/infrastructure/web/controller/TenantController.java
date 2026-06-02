package com.yoevent.auth_service.infrastructure.web.controller;

import com.yoevent.auth_service.domain.port.in.TenantUseCase;
import com.yoevent.auth_service.infrastructure.web.dto.TenantRequest;
import com.yoevent.auth_service.infrastructure.web.dto.TenantResponse;
import com.yoevent.auth_service.infrastructure.web.mapper.TenantMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/v1/tenants")
@RequiredArgsConstructor
public class TenantController {

    private final TenantUseCase tenantUseCase;

    @GetMapping
    public ResponseEntity<List<TenantResponse>> getAll() {
        return ResponseEntity.ok(tenantUseCase.findAll().stream()
                .map(TenantMapper::toResponse).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TenantResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(TenantMapper.toResponse(tenantUseCase.findById(id)));
    }

    @GetMapping("/by-slug/{slug}")
    public ResponseEntity<TenantResponse> getBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(TenantMapper.toResponse(tenantUseCase.findBySlug(slug)));
    }

    @PostMapping
    public ResponseEntity<TenantResponse> create(@RequestBody TenantRequest request) {
        return new ResponseEntity<>(TenantMapper.toResponse(tenantUseCase.save(TenantMapper.toDomain(request))), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TenantResponse> update(@PathVariable UUID id, @RequestBody TenantRequest request) {
        return ResponseEntity.ok(TenantMapper.toResponse(tenantUseCase.update(id, TenantMapper.toDomain(request))));
    }

    @PatchMapping("/{id}/upgrade-to-organization")
    public ResponseEntity<TenantResponse> upgradeToOrganization(@PathVariable UUID id) {
        return ResponseEntity.ok(TenantMapper.toResponse(tenantUseCase.upgradeToOrganization(id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        tenantUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
