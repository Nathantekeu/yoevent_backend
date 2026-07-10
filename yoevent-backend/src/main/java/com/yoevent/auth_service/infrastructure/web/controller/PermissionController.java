package com.yoevent.auth_service.infrastructure.web.controller;

import com.yoevent.auth_service.domain.port.in.PermissionUseCase;
import com.yoevent.auth_service.infrastructure.web.dto.PermissionRequest;
import com.yoevent.auth_service.infrastructure.web.dto.PermissionResponse;
import com.yoevent.auth_service.infrastructure.web.mapper.PermissionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/v1/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionUseCase permissionUseCase;

    @GetMapping
    public ResponseEntity<List<PermissionResponse>> getAll() {
        return ResponseEntity.ok(permissionUseCase.findAll().stream()
                .map(PermissionMapper::toResponse).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PermissionResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(PermissionMapper.toResponse(permissionUseCase.findById(id)));
    }

    @PostMapping
    public ResponseEntity<PermissionResponse> create(@RequestBody PermissionRequest request) {
        return new ResponseEntity<>(PermissionMapper.toResponse(permissionUseCase.save(PermissionMapper.toDomain(request))), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PermissionResponse> update(@PathVariable UUID id, @RequestBody PermissionRequest request) {
        return ResponseEntity.ok(PermissionMapper.toResponse(permissionUseCase.update(id, PermissionMapper.toDomain(request))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        permissionUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
