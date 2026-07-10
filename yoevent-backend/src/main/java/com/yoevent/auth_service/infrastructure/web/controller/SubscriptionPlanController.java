package com.yoevent.auth_service.infrastructure.web.controller;

import com.yoevent.auth_service.domain.port.in.SubscriptionPlanUseCase;
import com.yoevent.auth_service.infrastructure.web.dto.SubscriptionPlanRequest;
import com.yoevent.auth_service.infrastructure.web.dto.SubscriptionPlanResponse;
import com.yoevent.auth_service.infrastructure.web.mapper.SubscriptionPlanMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/v1/subscriptionplans")
@RequiredArgsConstructor
public class SubscriptionPlanController {

    private final SubscriptionPlanUseCase subscriptionPlanUseCase;

    @GetMapping
    public ResponseEntity<List<SubscriptionPlanResponse>> getAll() {
        return ResponseEntity.ok(subscriptionPlanUseCase.findAll().stream()
                .map(SubscriptionPlanMapper::toResponse).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubscriptionPlanResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(SubscriptionPlanMapper.toResponse(subscriptionPlanUseCase.findById(id)));
    }

    @PostMapping
    public ResponseEntity<SubscriptionPlanResponse> create(@RequestBody SubscriptionPlanRequest request) {
        return new ResponseEntity<>(SubscriptionPlanMapper.toResponse(
                subscriptionPlanUseCase.save(SubscriptionPlanMapper.toDomain(request))), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SubscriptionPlanResponse> update(@PathVariable UUID id, @RequestBody SubscriptionPlanRequest request) {
        return ResponseEntity.ok(SubscriptionPlanMapper.toResponse(
                subscriptionPlanUseCase.update(id, SubscriptionPlanMapper.toDomain(request))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        subscriptionPlanUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
