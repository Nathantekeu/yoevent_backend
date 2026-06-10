package com.yoevent.ticketing_service.infrastructure.web.controller;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.ticketing_service.domain.port.in.OrderUseCase;
import com.yoevent.ticketing_service.infrastructure.web.dto.OrderRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.OrderResponse;
import com.yoevent.ticketing_service.infrastructure.web.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderUseCase orderUseCase;

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAll() {
        return ResponseEntity.ok(orderUseCase.findAll().stream()
                .map(OrderMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @GetMapping("/me")
    public ResponseEntity<List<OrderResponse>> getMyOrders() {
        String userId = TenantContext.getUserId();
        if (userId == null || userId.isBlank()) {
            throw new com.yoevent.common.exception.TenantAccessDeniedException("User context is required");
        }
        return ResponseEntity.ok(orderUseCase.findByUserId(UUID.fromString(userId)).stream()
                .map(OrderMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderResponse>> getByUserId(@PathVariable UUID userId) {
        return ResponseEntity.ok(orderUseCase.findByUserId(userId).stream()
                .map(OrderMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(OrderMapper.toResponse(orderUseCase.findById(id)));
    }

    @GetMapping("/platform-fees/total")
    public ResponseEntity<BigDecimal> getTotalPlatformFees() {
        return ResponseEntity.ok(orderUseCase.sumPlatformFees());
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(
            @RequestBody OrderRequest request,
            @RequestHeader(value = "X-Plan-Tier", required = false) String planTier) {
        return new ResponseEntity<>(
                OrderMapper.toResponse(orderUseCase.save(OrderMapper.toDomain(request), planTier)),
                HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrderResponse> update(@PathVariable UUID id, @RequestBody OrderRequest request) {
        return ResponseEntity.ok(OrderMapper.toResponse(orderUseCase.update(id, OrderMapper.toDomain(request))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        orderUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
