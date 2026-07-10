package com.yoevent.payment_service.infrastructure.web.controller;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.common.tenant.TenantGuard;
import com.yoevent.payment_service.domain.port.in.RefundUseCase;
import com.yoevent.payment_service.infrastructure.web.dto.RefundRequest;
import com.yoevent.payment_service.infrastructure.web.dto.RefundResponse;
import com.yoevent.payment_service.infrastructure.web.mapper.RefundMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/refunds")
@RequiredArgsConstructor
public class RefundController {

    private final RefundUseCase refundUseCase;

    @GetMapping
    public ResponseEntity<List<RefundResponse>> getAll() {
        java.util.stream.Stream<com.yoevent.payment_service.domain.model.Refund> refunds =
                refundUseCase.findAll().stream();
        if (!TenantContext.isSuperAdminBypass()) {
            UUID tenantId = TenantGuard.currentTenantUuid();
            refunds = refunds.filter(r -> tenantId.equals(r.getTenantId()));
        }
        return ResponseEntity.ok(refunds
                .map(RefundMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RefundResponse> getById(@PathVariable UUID id) {
        com.yoevent.payment_service.domain.model.Refund refund = refundUseCase.findById(id);
        TenantGuard.requireTenantAccess(refund.getTenantId());
        return ResponseEntity.ok(RefundMapper.toResponse(refund));
    }

    @PostMapping
    public ResponseEntity<RefundResponse> create(@RequestBody RefundRequest request) {
        return new ResponseEntity<>(
                RefundMapper.toResponse(refundUseCase.save(
                        request.getPaymentId(), request.getAmount(), request.getReason())),
                HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RefundResponse> update(@PathVariable UUID id, @RequestBody RefundRequest request) {
        TenantGuard.requireTenantAccess(refundUseCase.findById(id).getTenantId());
        return ResponseEntity.ok(RefundMapper.toResponse(
                refundUseCase.update(id, RefundMapper.toDomain(request))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        TenantGuard.requireTenantAccess(refundUseCase.findById(id).getTenantId());
        refundUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
