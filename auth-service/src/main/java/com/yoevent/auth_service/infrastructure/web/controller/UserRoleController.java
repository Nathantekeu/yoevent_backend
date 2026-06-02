package com.yoevent.auth_service.infrastructure.web.controller;

import com.yoevent.auth_service.domain.port.in.UserRoleUseCase;
import com.yoevent.auth_service.infrastructure.web.dto.UserRoleRequest;
import com.yoevent.auth_service.infrastructure.web.dto.UserRoleResponse;
import com.yoevent.auth_service.infrastructure.web.mapper.UserRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/v1/userroles")
@RequiredArgsConstructor
public class UserRoleController {

    private final UserRoleUseCase userRoleUseCase;

    @GetMapping
    public ResponseEntity<List<UserRoleResponse>> getAll() {
        return ResponseEntity.ok(userRoleUseCase.findAll().stream()
                .map(UserRoleMapper::toResponse).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserRoleResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(UserRoleMapper.toResponse(userRoleUseCase.findById(id)));
    }

    @PostMapping
    public ResponseEntity<UserRoleResponse> create(@RequestBody UserRoleRequest request) {
        return new ResponseEntity<>(UserRoleMapper.toResponse(
                userRoleUseCase.save(UserRoleMapper.toDomain(request))), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserRoleResponse> update(@PathVariable UUID id, @RequestBody UserRoleRequest request) {
        return ResponseEntity.ok(UserRoleMapper.toResponse(
                userRoleUseCase.update(id, UserRoleMapper.toDomain(request))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        userRoleUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
