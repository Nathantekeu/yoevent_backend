package com.yoevent.payment_service.infrastructure.web.controller;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.common.tenant.TenantGuard;
import com.yoevent.payment_service.domain.model.Payment;
import com.yoevent.payment_service.domain.port.in.PaymentUseCase;
import com.yoevent.payment_service.domain.port.out.TicketingServicePort;
import com.yoevent.payment_service.infrastructure.web.dto.MobileMoneyStatusResponse;
import com.yoevent.payment_service.infrastructure.web.dto.PaymentRequest;
import com.yoevent.payment_service.infrastructure.web.dto.PaymentResponse;
import com.yoevent.payment_service.infrastructure.web.mapper.PaymentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentUseCase paymentUseCase;
    private final TicketingServicePort ticketingServicePort;

    @GetMapping
    public ResponseEntity<List<PaymentResponse>> getAll() {
        List<Payment> payments = TenantContext.isSuperAdminBypass()
                ? paymentUseCase.findAll()
                : paymentUseCase.findByTenantId(TenantGuard.currentTenantUuid());
        return ResponseEntity.ok(payments.stream()
                .map(PaymentMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @GetMapping("/mine")
    public ResponseEntity<List<PaymentResponse>> getMyTenantPayments() {
        return ResponseEntity.ok(paymentUseCase.findByTenantId(TenantGuard.currentTenantUuid()).stream()
                .map(PaymentMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @GetMapping("/me")
    public ResponseEntity<List<PaymentResponse>> getMyPayments() {
        String userId = TenantContext.getUserId();
        if (userId == null || userId.isBlank()) {
            throw new com.yoevent.common.exception.TenantAccessDeniedException("User context is required");
        }
        return ResponseEntity.ok(paymentUseCase.findByUserId(UUID.fromString(userId)).stream()
                .map(PaymentMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PaymentResponse>> getByUserId(@PathVariable UUID userId) {
        String currentUserId = TenantContext.getUserId();
        if (currentUserId == null || !currentUserId.equals(userId.toString())) {
            TenantGuard.requireTenantAccess(TenantGuard.currentTenantUuid());
        }
        return ResponseEntity.ok(paymentUseCase.findByUserId(userId).stream()
                .map(PaymentMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @GetMapping("/by-order/{orderId}")
    public ResponseEntity<List<PaymentResponse>> getByOrderId(@PathVariable UUID orderId) {
        return ResponseEntity.ok(paymentUseCase.findByOrderId(orderId).stream()
                .map(PaymentMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getById(@PathVariable UUID id) {
        Payment payment = paymentUseCase.findById(id);
        requireOwnerOrTenantAccess(payment);
        return ResponseEntity.ok(PaymentMapper.toResponse(payment));
    }

    @GetMapping("/{id}/mobile-money-status")
    public ResponseEntity<MobileMoneyStatusResponse> getMobileMoneyStatus(@PathVariable UUID id) {
        TenantGuard.requireTenantAccess(paymentUseCase.findById(id).getTenantId());
        PaymentUseCase.MobileMoneyStatus status = paymentUseCase.checkMobileMoneyStatus(id);
        MobileMoneyStatusResponse response = new MobileMoneyStatusResponse();
        response.setPaymentId(status.paymentId());
        response.setStatus(status.status());
        response.setProvider(status.provider());
        response.setReference(status.reference());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> create(@RequestBody PaymentRequest request) {
        PaymentUseCase.PaymentResult result = paymentUseCase.save(
                PaymentMapper.toDomain(request), request.getPhoneNumber(), request.getApplicationFeeAmount());
        PaymentResponse response = PaymentMapper.toResponse(result.payment());
        response.setClientSecret(result.clientSecret());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PaymentResponse> update(@PathVariable UUID id, @RequestBody PaymentRequest request) {
        requireOwnerOrTenantAccess(paymentUseCase.findById(id));
        return ResponseEntity.ok(PaymentMapper.toResponse(
                paymentUseCase.update(id, PaymentMapper.toDomain(request))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        requireOwnerOrTenantAccess(paymentUseCase.findById(id));
        paymentUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Payment owners (the attendee whose order this payment is for) may read/sync
    // their own payment; otherwise fall back to tenant-staff access (organizer/admin).
    private void requireOwnerOrTenantAccess(Payment payment) {
        String currentUserId = TenantContext.getUserId();
        if (currentUserId != null && payment.getOrderId() != null) {
            boolean isOwner = ticketingServicePort.getOrderOwnerId(payment.getOrderId())
                    .map(ownerId -> currentUserId.equals(ownerId.toString()))
                    .orElse(false);
            if (isOwner) {
                return;
            }
        }
        TenantGuard.requireTenantAccess(payment.getTenantId());
    }
}
