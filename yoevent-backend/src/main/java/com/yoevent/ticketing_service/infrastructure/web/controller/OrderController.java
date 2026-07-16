package com.yoevent.ticketing_service.infrastructure.web.controller;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.common.tenant.TenantGuard;
import com.yoevent.ticketing_service.domain.model.Order;
import com.yoevent.ticketing_service.domain.port.in.OrderUseCase;
import com.yoevent.ticketing_service.infrastructure.web.dto.OrderRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.OrderResponse;
import com.yoevent.ticketing_service.infrastructure.web.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
    private final com.yoevent.ticketing_service.domain.port.in.OrderItemUseCase orderItemUseCase;

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAll(
            @RequestParam(required = false) UUID eventId,
            @RequestParam(required = false) UUID locationId,
            @RequestParam(required = false) String status) {
        List<Order> orders = TenantContext.isSuperAdminBypass()
                ? orderUseCase.findAll()
                : orderUseCase.findByTenantId(TenantGuard.currentTenantUuid());

        java.util.stream.Stream<Order> stream = orders.stream();
        if (eventId != null) {
            stream = stream.filter(o -> eventId.equals(o.getEventId()));
        }
        if (status != null && !status.isBlank()) {
            stream = stream.filter(o -> status.equalsIgnoreCase(o.getStatus()));
        }
        if (locationId != null) {
            java.util.Set<UUID> orderIdsAtLocation = orderItemUseCase.findAll().stream()
                    .filter(item -> item.getTicketType() != null && locationId.equals(item.getTicketType().getLocationId()))
                    .map(item -> item.getOrder() != null ? item.getOrder().getOrderId() : null)
                    .filter(java.util.Objects::nonNull)
                    .collect(Collectors.toSet());
            stream = stream.filter(o -> orderIdsAtLocation.contains(o.getOrderId()));
        }

        return ResponseEntity.ok(stream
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
        Order order = orderUseCase.findById(id);
        requireOwnerOrTenantAccess(order);
        return ResponseEntity.ok(OrderMapper.toResponse(order));
    }

    // Used internally by other services (e.g. payments) to establish order
    // ownership without exposing full order details or requiring tenant match.
    @GetMapping("/{id}/owner")
    public ResponseEntity<java.util.Map<String, UUID>> getOwner(@PathVariable UUID id) {
        return ResponseEntity.ok(java.util.Map.of("userId", orderUseCase.findById(id).getUserId()));
    }

    @GetMapping("/platform-fees/total")
    @PreAuthorize("hasAuthority('SCOPE_SUPER_ADMIN')")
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
        requireOwnerOrTenantAccess(orderUseCase.findById(id));
        return ResponseEntity.ok(OrderMapper.toResponse(orderUseCase.update(id, OrderMapper.toDomain(request))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        requireOwnerOrTenantAccess(orderUseCase.findById(id));
        orderUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Order owners (the attendee who bought the ticket) may update/cancel their
    // own order; otherwise fall back to tenant-staff access (organizer/admin).
    private void requireOwnerOrTenantAccess(Order order) {
        String currentUserId = TenantContext.getUserId();
        if (currentUserId != null && order.getUserId() != null
                && currentUserId.equals(order.getUserId().toString())) {
            return;
        }
        TenantGuard.requireTenantAccess(order.getTenantId());
    }
}
