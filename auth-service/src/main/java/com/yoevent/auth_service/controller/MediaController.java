package com.yoevent.auth_service.controller;

import com.yoevent.auth_service.entity.Tenant;
import com.yoevent.auth_service.entity.User;
import com.yoevent.auth_service.exception.ResourceNotFoundException;
import com.yoevent.auth_service.repository.TenantRepository;
import com.yoevent.auth_service.repository.UserRepository;
import com.yoevent.auth_service.service.CloudinaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/media")
@RequiredArgsConstructor
public class MediaController {

    private final CloudinaryService cloudinaryService;
    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;

    /** Upload a tenant logo and persist the URL. */
    @PostMapping("/tenants/{tenantId}/logo")
    public ResponseEntity<Map<String, String>> uploadTenantLogo(
            @PathVariable UUID tenantId,
            @RequestParam("file") MultipartFile file) {

        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found: " + tenantId));

        String url = cloudinaryService.upload(file, "tenants/logos");
        tenant.setLogo(url);
        tenantRepository.save(tenant);

        return ResponseEntity.ok(Map.of("url", url));
    }

    /** Upload a tenant banner and persist the URL. */
    @PostMapping("/tenants/{tenantId}/banner")
    public ResponseEntity<Map<String, String>> uploadTenantBanner(
            @PathVariable UUID tenantId,
            @RequestParam("file") MultipartFile file) {

        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found: " + tenantId));

        String url = cloudinaryService.upload(file, "tenants/banners");
        tenant.setBannerUrl(url);
        tenantRepository.save(tenant);

        return ResponseEntity.ok(Map.of("url", url));
    }

    /** Upload a user avatar and persist the URL. */
    @PostMapping("/users/{userId}/avatar")
    public ResponseEntity<Map<String, String>> uploadUserAvatar(
            @PathVariable UUID userId,
            @RequestParam("file") MultipartFile file) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        String url = cloudinaryService.upload(file, "users/avatars");
        user.setAvatar(url);
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("url", url));
    }
}
