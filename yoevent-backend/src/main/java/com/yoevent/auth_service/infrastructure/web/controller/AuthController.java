package com.yoevent.auth_service.infrastructure.web.controller;

import com.yoevent.auth_service.domain.model.AuthResult;
import com.yoevent.auth_service.domain.model.RegisterCommand;
import com.yoevent.auth_service.domain.port.in.AuthUseCase;
import com.yoevent.auth_service.infrastructure.web.dto.AuthResponse;
import com.yoevent.auth_service.infrastructure.web.dto.LoginRequest;
import com.yoevent.auth_service.infrastructure.web.dto.RegisterRequest;
import com.yoevent.auth_service.infrastructure.web.dto.UpgradeRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;


@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthUseCase authUseCase;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(toResponse(authUseCase.login(request.getEmail(), request.getPassword())));
    }

    @PostMapping("/super-admin/login")
    public ResponseEntity<AuthResponse> superAdminLogin(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(toResponse(authUseCase.superAdminLogin(request.getEmail(), request.getPassword())));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        RegisterCommand command = RegisterCommand.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .password(request.getPassword())
                .workspaceName(request.getWorkspaceName())
                .type(request.getType())
                .logo(request.getLogo())
                .bannerUrl(request.getBannerUrl())
                .isAttendee(request.getIsAttendee())
                .build();
        return new ResponseEntity<>(toResponse(authUseCase.register(command)), HttpStatus.CREATED);
    }

    @PostMapping("/upgrade-to-organizer")
    public ResponseEntity<AuthResponse> upgradeToOrganizer(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UpgradeRequest request) {
        UUID userId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(toResponse(
                authUseCase.upgradeToOrganizer(userId, request.getWorkspaceName(), request.getType(), request.getPlanName())));
    }

    @PostMapping("/downgrade-to-individual")
    public ResponseEntity<AuthResponse> downgradeToIndividual(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) UUID userId) {
        UUID finalUserId = userId != null ? userId : (jwt != null ? UUID.fromString(jwt.getSubject()) : null);
        if (finalUserId == null) {
            throw new com.yoevent.auth_service.infrastructure.exception.BadRequestException("User ID is required");
        }
        return ResponseEntity.ok(toResponse(authUseCase.downgradeToIndividual(finalUserId)));
    }

    private AuthResponse toResponse(AuthResult result) {
        return AuthResponse.builder()
                .token(result.getToken())
                .userId(result.getUserId())
                .tenantId(result.getTenantId())
                .email(result.getEmail())
                .planTier(result.getPlanTier())
                .build();
    }
}
