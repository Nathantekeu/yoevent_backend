package com.yoevent.auth_service.infrastructure.web.controller;

import com.yoevent.auth_service.domain.port.in.UserUseCase;
import com.yoevent.auth_service.infrastructure.exception.BadRequestException;
import com.yoevent.auth_service.infrastructure.persistence.repository.UserRepository;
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

    private static final int BASIC_MAX_USERS = 5;

    private final UserUseCase userUseCase;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAll() {
        return ResponseEntity.ok(userUseCase.findAll().stream()
                .map(UserMapper::toResponse).collect(Collectors.toList()));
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
            String tier = planTier != null ? planTier.toUpperCase() : "FREE";

            if ("FREE".equals(tier)) {
                throw new BadRequestException(
                        "FREE plan does not support staff management. Upgrade to BASIC or PREMIUM.");
            }

            long current = userRepository.countByTenantId(tenantId);
            if ("BASIC".equals(tier) && current >= BASIC_MAX_USERS) {
                throw new BadRequestException(
                        "BASIC plan is limited to " + BASIC_MAX_USERS + " team members. Upgrade to PREMIUM.");
            }
        }

        return new ResponseEntity<>(
                UserMapper.toResponse(userUseCase.save(UserMapper.toDomain(request))), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> update(@PathVariable UUID id, @RequestBody UserRequest request) {
        return ResponseEntity.ok(UserMapper.toResponse(userUseCase.update(id, UserMapper.toDomain(request))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        userUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
