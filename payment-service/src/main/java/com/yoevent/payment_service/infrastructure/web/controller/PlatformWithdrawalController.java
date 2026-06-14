package com.yoevent.payment_service.infrastructure.web.controller;

import com.yoevent.payment_service.domain.port.in.PlatformWithdrawalUseCase;
import com.yoevent.payment_service.infrastructure.web.dto.PlatformWithdrawalResponse;
import com.yoevent.payment_service.infrastructure.web.mapper.PlatformWithdrawalMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/platform")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('SCOPE_SUPER_ADMIN')")
public class PlatformWithdrawalController {

    private final PlatformWithdrawalUseCase platformWithdrawalUseCase;

    @GetMapping("/revenue")
    public ResponseEntity<Map<String, BigDecimal>> getPlatformRevenue() {
        return ResponseEntity.ok(platformWithdrawalUseCase.getPlatformRevenue());
    }

    @PostMapping("/withdrawals")
    public ResponseEntity<PlatformWithdrawalResponse> recordWithdrawal(@RequestBody Map<String, Object> body) {
        BigDecimal amount = new BigDecimal(body.getOrDefault("amount", "0").toString());
        String note = body.getOrDefault("note", "").toString();
        return new ResponseEntity<>(
                PlatformWithdrawalMapper.toResponse(platformWithdrawalUseCase.recordWithdrawal(amount, note)),
                HttpStatus.CREATED);
    }

    @GetMapping("/withdrawals")
    public ResponseEntity<List<PlatformWithdrawalResponse>> getWithdrawals() {
        return ResponseEntity.ok(platformWithdrawalUseCase.findAll().stream()
                .map(PlatformWithdrawalMapper::toResponse)
                .collect(Collectors.toList()));
    }
}
