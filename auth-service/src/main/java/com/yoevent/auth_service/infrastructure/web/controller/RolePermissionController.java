package com.yoevent.auth_service.infrastructure.web.controller;

import com.yoevent.auth_service.domain.port.in.RolePermissionUseCase;
import com.yoevent.auth_service.infrastructure.web.dto.RolePermissionRequest;
import com.yoevent.auth_service.infrastructure.web.dto.RolePermissionResponse;
import com.yoevent.auth_service.infrastructure.web.mapper.RolePermissionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/v1/rolepermissions")
@RequiredArgsConstructor
public class RolePermissionController {

    private final RolePermissionUseCase rolePermissionUseCase;

    @GetMapping
    public ResponseEntity<List<RolePermissionResponse>> getAll() {
        return ResponseEntity.ok(rolePermissionUseCase.findAll().stream()
                .map(RolePermissionMapper::toResponse).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RolePermissionResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(RolePermissionMapper.toResponse(rolePermissionUseCase.findById(id)));
    }

    @PostMapping
    public ResponseEntity<RolePermissionResponse> create(@RequestBody RolePermissionRequest request) {
        return new ResponseEntity<>(RolePermissionMapper.toResponse(
                rolePermissionUseCase.save(RolePermissionMapper.toDomain(request))), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RolePermissionResponse> update(@PathVariable UUID id, @RequestBody RolePermissionRequest request) {
        return ResponseEntity.ok(RolePermissionMapper.toResponse(
                rolePermissionUseCase.update(id, RolePermissionMapper.toDomain(request))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        rolePermissionUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
