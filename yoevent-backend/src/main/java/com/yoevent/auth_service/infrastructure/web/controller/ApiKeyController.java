package com.yoevent.auth_service.infrastructure.web.controller;

import com.yoevent.auth_service.application.service.ApiKeyService;
import com.yoevent.auth_service.infrastructure.persistence.entity.TenantApiKey;
import com.yoevent.common.tenant.TenantGuard;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenants/{tenantId}/api-keys")
@RequiredArgsConstructor
public class ApiKeyController {

    private final ApiKeyService apiKeyService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> generate(
            @PathVariable UUID tenantId,
            @RequestBody Map<String, String> body) {
        TenantGuard.requireTenantAccess(tenantId);
        String name = body.getOrDefault("name", "Default Key");
        String rawKey = apiKeyService.generate(tenantId, name);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "rawKey", rawKey,
                "message", "Store this key securely — it will not be shown again."
        ));
    }

    @GetMapping
    public ResponseEntity<List<TenantApiKey>> list(@PathVariable UUID tenantId) {
        TenantGuard.requireTenantAccess(tenantId);
        return ResponseEntity.ok(apiKeyService.listForTenant(tenantId));
    }

    @DeleteMapping("/{keyId}")
    public ResponseEntity<Void> revoke(
            @PathVariable UUID tenantId,
            @PathVariable UUID keyId) {
        TenantGuard.requireTenantAccess(tenantId);
        apiKeyService.revoke(tenantId, keyId);
        return ResponseEntity.noContent().build();
    }
}
