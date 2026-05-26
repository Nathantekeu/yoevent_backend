package com.yoevent.auth_service.controller;

import com.yoevent.auth_service.dto.AuthResponse;
import com.yoevent.auth_service.dto.LoginRequest;
import com.yoevent.auth_service.dto.RegisterRequest;
import com.yoevent.auth_service.dto.UpgradeRequest;
import com.yoevent.auth_service.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authenticationService.login(request));
    }

    @PostMapping("/super-admin/login")
    public ResponseEntity<AuthResponse> superAdminLogin(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authenticationService.superAdminLogin(request));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return new ResponseEntity<>(authenticationService.register(request), HttpStatus.CREATED);
    }

    @PostMapping("/upgrade-to-organizer")
    public ResponseEntity<AuthResponse> upgradeToOrganizer(@Valid @RequestBody UpgradeRequest request) {
        return ResponseEntity.ok(authenticationService.upgradeToOrganizer(request.getUserId(), request.getWorkspaceName(), request.getType()));
    }
}
