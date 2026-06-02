package com.yoevent.ticketing_service.infrastructure.web.controller;

import com.yoevent.ticketing_service.infrastructure.web.dto.OrderRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.OrderResponse;
import com.yoevent.ticketing_service.application.service.OrderService;
import com.yoevent.ticketing_service.infrastructure.persistence.entity.PlatformWithdrawal;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.OrderRepository;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.PlatformWithdrawalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;


@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService service;
    private final OrderRepository orderRepository;
    private final PlatformWithdrawalRepository withdrawalRepository;

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderResponse>> getByUserId(@PathVariable UUID userId) {
        return ResponseEntity.ok(service.findByUserId(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(
            @RequestBody OrderRequest request,
            @RequestHeader(value = "X-Plan-Tier", required = false) String planTier) {
        return new ResponseEntity<>(service.save(request, planTier), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrderResponse> update(@PathVariable UUID id, @RequestBody OrderRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /** Returns total platform fees collected, total withdrawn, and available balance. */
    @GetMapping("/platform-revenue")
    public ResponseEntity<Map<String, BigDecimal>> getPlatformRevenue() {
        BigDecimal collected = orderRepository.sumPlatformFees();
        BigDecimal withdrawn = withdrawalRepository.sumWithdrawals();
        BigDecimal safe_collected = collected != null ? collected : BigDecimal.ZERO;
        BigDecimal safe_withdrawn = withdrawn != null ? withdrawn : BigDecimal.ZERO;
        return ResponseEntity.ok(Map.of(
                "totalCollected", safe_collected,
                "totalWithdrawn", safe_withdrawn,
                "availableBalance", safe_collected.subtract(safe_withdrawn)
        ));
    }

    /** Records a manual withdrawal / payout to an organizer against the platform balance. */
    @PostMapping("/platform-withdrawals")
    public ResponseEntity<PlatformWithdrawal> recordWithdrawal(@RequestBody Map<String, Object> body) {
        BigDecimal amount = new BigDecimal(body.getOrDefault("amount", "0").toString());
        String note = body.getOrDefault("note", "").toString();
        PlatformWithdrawal withdrawal = PlatformWithdrawal.builder()
                .amount(amount)
                .note(note)
                .recordedAt(LocalDateTime.now())
                .build();
        return new ResponseEntity<>(withdrawalRepository.save(withdrawal), HttpStatus.CREATED);
    }

    /** Lists all recorded withdrawals. */
    @GetMapping("/platform-withdrawals")
    public ResponseEntity<List<PlatformWithdrawal>> getWithdrawals() {
        return ResponseEntity.ok(withdrawalRepository.findAll());
    }
}