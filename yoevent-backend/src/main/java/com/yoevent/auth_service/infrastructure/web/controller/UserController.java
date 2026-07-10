package com.yoevent.auth_service.infrastructure.web.controller;

import com.yoevent.auth_service.application.service.PlanLimitService;
import com.yoevent.auth_service.domain.port.in.UserUseCase;
import com.yoevent.auth_service.infrastructure.exception.BadRequestException;
import com.yoevent.auth_service.infrastructure.persistence.repository.UserRepository;
import com.yoevent.auth_service.infrastructure.web.dto.TenantLimitsResponse;
import com.yoevent.auth_service.infrastructure.web.dto.UserRequest;
import com.yoevent.auth_service.infrastructure.web.dto.UserResponse;
import com.yoevent.auth_service.infrastructure.web.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserUseCase userUseCase;
    private final UserRepository userRepository;
    private final PlanLimitService planLimitService;

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAll() {
        return ResponseEntity.ok(userUseCase.findAll().stream()
                .map(UserMapper::toResponse).collect(Collectors.toList()));
    }

    @GetMapping("/owner")
    public ResponseEntity<UserResponse> getOwnerByTenantId(@RequestParam UUID tenantId) {
        return userUseCase.findOwnerByTenantId(tenantId)
                .map(u -> ResponseEntity.ok(UserMapper.toResponse(u)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(UserMapper.toResponse(userUseCase.findById(id)));
    }

    @PostMapping
    public ResponseEntity<UserResponse> create(
            @RequestBody UserRequest request,
            @RequestHeader(value = "X-Plan-Tier", required = false) String planTier) {

        UUID tenantId = request.getTenantId();
        if (tenantId != null) {
            TenantLimitsResponse limits = planLimitService.getLimitsForTenant(tenantId);
            String tier = limits.getPlanName() != null ? limits.getPlanName().toUpperCase() : "FREE";

            if ("FREE".equals(tier)) {
                throw new BadRequestException(
                        "FREE plan does not support staff management. Upgrade to BASIC or PREMIUM.");
            }

            long current = userRepository.countByTenantId(tenantId);
            if (limits.getMaxUsers() != null && current >= limits.getMaxUsers()) {
                throw new BadRequestException(
                        tier + " plan is limited to " + limits.getMaxUsers() + " team members. Upgrade to continue.");
            }
        }

        return new ResponseEntity<>(
                UserMapper.toResponse(userUseCase.save(UserMapper.toDomain(request))), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> update(@PathVariable UUID id, @RequestBody UserRequest request) {
        return ResponseEntity.ok(UserMapper.toResponse(userUseCase.update(id, UserMapper.toDomain(request))));
    }

    @PatchMapping("/{id}/block")
    public ResponseEntity<UserResponse> block(@PathVariable UUID id) {
        return ResponseEntity.ok(UserMapper.toResponse(userUseCase.blockUser(id)));
    }

    @PatchMapping("/{id}/unblock")
    public ResponseEntity<UserResponse> unblock(@PathVariable UUID id) {
        return ResponseEntity.ok(UserMapper.toResponse(userUseCase.unblockUser(id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        userUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
