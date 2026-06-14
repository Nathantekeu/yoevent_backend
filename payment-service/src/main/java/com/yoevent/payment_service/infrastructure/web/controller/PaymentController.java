package com.yoevent.payment_service.infrastructure.web.controller;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.common.tenant.TenantGuard;
import com.yoevent.payment_service.domain.model.Payment;
import com.yoevent.payment_service.domain.port.in.PaymentUseCase;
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

    @GetMapping("/by-order/{orderId}")
    public ResponseEntity<List<PaymentResponse>> getByOrderId(@PathVariable UUID orderId) {
        return ResponseEntity.ok(paymentUseCase.findByOrderId(orderId).stream()
                .map(PaymentMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getById(@PathVariable UUID id) {
        Payment payment = paymentUseCase.findById(id);
        TenantGuard.requireTenantAccess(payment.getTenantId());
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
        TenantGuard.requireTenantAccess(paymentUseCase.findById(id).getTenantId());
        return ResponseEntity.ok(PaymentMapper.toResponse(
                paymentUseCase.update(id, PaymentMapper.toDomain(request))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        TenantGuard.requireTenantAccess(paymentUseCase.findById(id).getTenantId());
        paymentUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
