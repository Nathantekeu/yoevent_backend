package com.yoevent.auth_service.infrastructure.web.controller;

import com.yoevent.auth_service.domain.port.in.RoleUseCase;
import com.yoevent.auth_service.infrastructure.web.dto.RoleRequest;
import com.yoevent.auth_service.infrastructure.web.dto.RoleResponse;
import com.yoevent.auth_service.infrastructure.web.mapper.RoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleUseCase roleUseCase;

    @GetMapping
    public ResponseEntity<List<RoleResponse>> getAll() {
        return ResponseEntity.ok(roleUseCase.findAll().stream()
                .map(RoleMapper::toResponse).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoleResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(RoleMapper.toResponse(roleUseCase.findById(id)));
    }

    @PostMapping
    public ResponseEntity<RoleResponse> create(@RequestBody RoleRequest request) {
        return new ResponseEntity<>(RoleMapper.toResponse(roleUseCase.save(RoleMapper.toDomain(request))), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RoleResponse> update(@PathVariable UUID id, @RequestBody RoleRequest request) {
        return ResponseEntity.ok(RoleMapper.toResponse(roleUseCase.update(id, RoleMapper.toDomain(request))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        roleUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
