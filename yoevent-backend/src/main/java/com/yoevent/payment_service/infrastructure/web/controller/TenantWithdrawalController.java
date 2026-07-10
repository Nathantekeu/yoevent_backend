package com.yoevent.payment_service.infrastructure.web.controller;

import com.yoevent.common.tenant.TenantGuard;
import com.yoevent.payment_service.domain.port.in.TenantWithdrawalUseCase;
import com.yoevent.payment_service.infrastructure.web.dto.BalanceResponse;
import com.yoevent.payment_service.infrastructure.web.dto.TenantWithdrawalRequest;
import com.yoevent.payment_service.infrastructure.web.dto.TenantWithdrawalResponse;
import com.yoevent.payment_service.infrastructure.web.mapper.TenantWithdrawalMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/payments/withdrawals")
@RequiredArgsConstructor
public class TenantWithdrawalController {

    private final TenantWithdrawalUseCase tenantWithdrawalUseCase;

    @GetMapping("/balance")
    @PreAuthorize("hasAnyAuthority('SCOPE_TENANT_OWNER','SCOPE_ORGANIZER','SCOPE_SUPER_ADMIN')")
    public ResponseEntity<BalanceResponse> getBalance() {
        var tenantId = TenantGuard.currentTenantUuid();
        return ResponseEntity.ok(BalanceResponse.builder()
                .tenantId(tenantId)
                .availableBalance(tenantWithdrawalUseCase.getAvailableBalance(tenantId))
                .currency("XAF")
                .build());
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('SCOPE_TENANT_OWNER','SCOPE_SUPER_ADMIN')")
    public ResponseEntity<TenantWithdrawalResponse> withdraw(@RequestBody TenantWithdrawalRequest request) {
        return new ResponseEntity<>(
                TenantWithdrawalMapper.toResponse(tenantWithdrawalUseCase.withdraw(
                        TenantGuard.currentTenantUuid(),
                        request.getAmount(),
                        request.getCurrency(),
                        request.getProvider())),
                HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('SCOPE_TENANT_OWNER','SCOPE_ORGANIZER','SCOPE_SUPER_ADMIN')")
    public ResponseEntity<List<TenantWithdrawalResponse>> getWithdrawals() {
        return ResponseEntity.ok(tenantWithdrawalUseCase.getWithdrawalsByTenantId(TenantGuard.currentTenantUuid())
                .stream()
                .map(TenantWithdrawalMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('SCOPE_TENANT_OWNER','SCOPE_SUPER_ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        tenantWithdrawalUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
