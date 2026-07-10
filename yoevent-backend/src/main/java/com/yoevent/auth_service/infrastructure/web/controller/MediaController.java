package com.yoevent.auth_service.infrastructure.web.controller;

import com.yoevent.auth_service.domain.port.in.MediaUseCase;
import com.yoevent.auth_service.infrastructure.exception.BadRequestException;
import com.yoevent.common.tenant.TenantGuard;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/media")
@RequiredArgsConstructor
public class MediaController {

    private final MediaUseCase mediaUseCase;

    @PostMapping("/tenants/{tenantId}/logo")
    @PreAuthorize("hasAnyAuthority('SCOPE_TENANT_OWNER','SCOPE_SUPER_ADMIN')")
    public ResponseEntity<Map<String, String>> uploadTenantLogo(
            @PathVariable UUID tenantId,
            @RequestParam("file") MultipartFile file) {
        TenantGuard.requireTenantAccess(tenantId);
        String url = mediaUseCase.uploadTenantLogo(
                tenantId, readBytes(file), file.getOriginalFilename(), file.getContentType());
        return ResponseEntity.ok(Map.of("url", url));
    }

    @PostMapping("/tenants/{tenantId}/banner")
    @PreAuthorize("hasAnyAuthority('SCOPE_TENANT_OWNER','SCOPE_SUPER_ADMIN')")
    public ResponseEntity<Map<String, String>> uploadTenantBanner(
            @PathVariable UUID tenantId,
            @RequestParam("file") MultipartFile file) {
        TenantGuard.requireTenantAccess(tenantId);
        String url = mediaUseCase.uploadTenantBanner(
                tenantId, readBytes(file), file.getOriginalFilename(), file.getContentType());
        return ResponseEntity.ok(Map.of("url", url));
    }

    @PostMapping("/users/{userId}/avatar")
    public ResponseEntity<Map<String, String>> uploadUserAvatar(
            @PathVariable UUID userId,
            @RequestParam("file") MultipartFile file) {
        String url = mediaUseCase.uploadUserAvatar(
                userId, readBytes(file), file.getOriginalFilename(), file.getContentType());
        return ResponseEntity.ok(Map.of("url", url));
    }

    private byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new BadRequestException("Cannot read uploaded file: " + e.getMessage());
        }
    }
}
