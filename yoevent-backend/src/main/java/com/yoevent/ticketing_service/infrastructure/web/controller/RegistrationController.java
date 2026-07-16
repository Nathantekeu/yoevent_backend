package com.yoevent.ticketing_service.infrastructure.web.controller;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.common.tenant.TenantGuard;
import com.yoevent.ticketing_service.domain.port.in.RegistrationUseCase;
import com.yoevent.ticketing_service.infrastructure.web.dto.RegistrationRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.RegistrationResponse;
import com.yoevent.ticketing_service.infrastructure.web.mapper.RegistrationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/registrations")
@RequiredArgsConstructor
public class RegistrationController {

    private final RegistrationUseCase registrationUseCase;

    @GetMapping
    public ResponseEntity<List<RegistrationResponse>> getAll() {
        List<com.yoevent.ticketing_service.domain.model.Registration> registrations =
                TenantContext.isSuperAdminBypass()
                        ? registrationUseCase.findAll()
                        : registrationUseCase.findByTenantId(TenantGuard.currentTenantUuid());
        return ResponseEntity.ok(registrations.stream()
                .map(RegistrationMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RegistrationResponse> getById(@PathVariable UUID id) {
        com.yoevent.ticketing_service.domain.model.Registration registration = registrationUseCase.findById(id);
        requireOwnerOrTenantAccess(registration);
        return ResponseEntity.ok(RegistrationMapper.toResponse(registration));
    }

    @GetMapping("/mine")
    public ResponseEntity<List<RegistrationResponse>> getMyTenantRegistrations() {
        return ResponseEntity.ok(registrationUseCase.findByTenantId(TenantGuard.currentTenantUuid()).stream()
                .map(RegistrationMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @GetMapping("/me")
    public ResponseEntity<List<RegistrationResponse>> getMyRegistrations() {
        String userId = TenantContext.getUserId();
        if (userId == null || userId.isBlank()) {
            throw new com.yoevent.common.exception.TenantAccessDeniedException("User context is required");
        }
        return ResponseEntity.ok(registrationUseCase.findByUserId(UUID.fromString(userId)).stream()
                .map(RegistrationMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @PostMapping
    public ResponseEntity<RegistrationResponse> create(
            @RequestBody RegistrationRequest request,
            @RequestHeader(value = "X-Plan-Tier", required = false) String planTier) {
        return new ResponseEntity<>(
                RegistrationMapper.toResponse(
                        registrationUseCase.save(RegistrationMapper.toDomain(request), planTier)),
                HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RegistrationResponse> update(@PathVariable UUID id, @RequestBody RegistrationRequest request) {
        TenantGuard.requireTenantAccess(registrationUseCase.findById(id).getTenantId());
        return ResponseEntity.ok(RegistrationMapper.toResponse(
                registrationUseCase.update(id, RegistrationMapper.toDomain(request))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        TenantGuard.requireTenantAccess(registrationUseCase.findById(id).getTenantId());
        registrationUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/checkin")
    public ResponseEntity<RegistrationResponse> checkIn(@PathVariable UUID id) {
        TenantGuard.requireTenantAccess(registrationUseCase.findById(id).getTenantId());
        return ResponseEntity.ok(RegistrationMapper.toResponse(registrationUseCase.checkIn(id)));
    }

    @GetMapping("/location/{locationId}")
    public ResponseEntity<List<RegistrationResponse>> getByLocation(@PathVariable UUID locationId) {
        return ResponseEntity.ok(registrationUseCase.findByLocationId(locationId).stream()
                .map(RegistrationMapper::toResponse).collect(Collectors.toList()));
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<RegistrationResponse>> getByEvent(@PathVariable UUID eventId) {
        return ResponseEntity.ok(registrationUseCase.findByEventId(eventId).stream()
                .map(RegistrationMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @GetMapping("/verify")
    public ResponseEntity<Boolean> verifyRegistration(
            @RequestParam UUID userId,
            @RequestParam UUID eventId) {
        return ResponseEntity.ok(registrationUseCase.existsByUserIdAndEventId(userId, eventId));
    }

    private void requireOwnerOrTenantAccess(com.yoevent.ticketing_service.domain.model.Registration registration) {
        String currentUserId = TenantContext.getUserId();
        if (currentUserId != null && registration.getUserId() != null
                && currentUserId.equals(registration.getUserId().toString())) {
            return;
        }
        TenantGuard.requireTenantAccess(registration.getTenantId());
    }
}
