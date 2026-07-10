package com.yoevent.auth_service.infrastructure.web.controller;

import com.yoevent.auth_service.domain.port.in.TenantSettingsUseCase;
import com.yoevent.common.tenant.TenantGuard;
import com.yoevent.auth_service.infrastructure.exception.BadRequestException;
import com.yoevent.auth_service.infrastructure.web.dto.TenantSettingsRequest;
import com.yoevent.auth_service.infrastructure.web.dto.TenantSettingsResponse;
import com.yoevent.auth_service.infrastructure.web.mapper.TenantSettingsMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/v1/tenantsettingss")
@RequiredArgsConstructor
public class TenantSettingsController {

    private final TenantSettingsUseCase tenantSettingsUseCase;

    @GetMapping
    public ResponseEntity<List<TenantSettingsResponse>> getAll() {
        return ResponseEntity.ok(tenantSettingsUseCase.findAll().stream()
                .map(TenantSettingsMapper::toResponse).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TenantSettingsResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(TenantSettingsMapper.toResponse(tenantSettingsUseCase.findById(id)));
    }

    @GetMapping("/domain/{domain}")
    public ResponseEntity<TenantSettingsResponse> getByDomain(@PathVariable String domain) {
        return ResponseEntity.ok(TenantSettingsMapper.toResponse(tenantSettingsUseCase.findByCustomDomain(domain)));
    }

    @GetMapping("/mine")
    public ResponseEntity<TenantSettingsResponse> getMyTenantSettings() {
        return ResponseEntity.ok(TenantSettingsMapper.toResponse(
                tenantSettingsUseCase.findByTenantId(TenantGuard.currentTenantUuid())));
    }

    @GetMapping("/by-tenant/{tenantId}")
    public ResponseEntity<TenantSettingsResponse> getByTenantId(@PathVariable UUID tenantId) {
        TenantGuard.requireTenantAccess(tenantId);
        return ResponseEntity.ok(TenantSettingsMapper.toResponse(tenantSettingsUseCase.findByTenantId(tenantId)));
    }

    @PostMapping
    public ResponseEntity<TenantSettingsResponse> create(
            @RequestBody TenantSettingsRequest request,
            @RequestHeader(value = "X-Plan-Tier", required = false) String planTier) {
        assertDomainAllowed(request, planTier);
        assertPremiumFields(request, planTier);
        return new ResponseEntity<>(TenantSettingsMapper.toResponse(
                tenantSettingsUseCase.save(TenantSettingsMapper.toDomain(request))), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TenantSettingsResponse> update(
            @PathVariable UUID id,
            @RequestBody TenantSettingsRequest request,
            @RequestHeader(value = "X-Plan-Tier", required = false) String planTier) {
        assertDomainAllowed(request, planTier);
        assertPremiumFields(request, planTier);
        return ResponseEntity.ok(TenantSettingsMapper.toResponse(
                tenantSettingsUseCase.update(id, TenantSettingsMapper.toDomain(request))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        tenantSettingsUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void assertDomainAllowed(TenantSettingsRequest request, String planTier) {
        if (request.getCustomDomain() == null || request.getCustomDomain().isBlank()) return;
        String tier = planTier != null ? planTier.toUpperCase() : "FREE";
        if ("FREE".equals(tier) || "BASIC".equals(tier)) {
            throw new BadRequestException(
                    "Custom domain requires a PREMIUM plan. Upgrade to enable this feature.");
        }
    }

    private void assertPremiumFields(TenantSettingsRequest request, String planTier) {
        boolean hasPremiumField =
                (request.getAccentColor()          != null && !request.getAccentColor().isBlank())        ||
                (request.getBackgroundImageUrl()   != null && !request.getBackgroundImageUrl().isBlank()) ||
                (request.getSocialLinks()          != null && !request.getSocialLinks().isBlank())         ||
                (request.getCustomCss()            != null && !request.getCustomCss().isBlank());

        if (!hasPremiumField) return;
        String tier = planTier != null ? planTier.toUpperCase() : "FREE";
        if (!"PREMIUM".equals(tier)) {
            throw new BadRequestException(
                    "Advanced branding options (accent color, background image, social links, custom CSS) require a PREMIUM plan.");
        }
    }
}
