package com.yoevent.payment_service.infrastructure.web.controller;

import com.yoevent.common.tenant.TenantGuard;
import com.yoevent.payment_service.domain.port.in.SubscriptionPaymentUseCase;
import com.yoevent.payment_service.infrastructure.web.dto.SubscriptionMobileMoneyStatusResponse;
import com.yoevent.payment_service.infrastructure.web.dto.SubscriptionPaymentRequest;
import com.yoevent.payment_service.infrastructure.web.dto.SubscriptionPaymentResponse;
import com.yoevent.payment_service.infrastructure.web.mapper.SubscriptionPaymentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
public class SubscriptionPaymentController {

    private final SubscriptionPaymentUseCase subscriptionPaymentUseCase;

    @GetMapping("/mine")
    public ResponseEntity<List<SubscriptionPaymentResponse>> getMySubscriptions() {
        return ResponseEntity.ok(subscriptionPaymentUseCase.findByTenantId(TenantGuard.currentTenantUuid()).stream()
                .map(SubscriptionPaymentMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubscriptionPaymentResponse> getById(@PathVariable UUID id) {
        com.yoevent.payment_service.domain.model.SubscriptionPayment subscription =
                subscriptionPaymentUseCase.findById(id);
        TenantGuard.requireTenantAccess(subscription.getTenantId());
        return ResponseEntity.ok(SubscriptionPaymentMapper.toResponse(subscription));
    }

    @PostMapping
    public ResponseEntity<SubscriptionPaymentResponse> subscribe(@RequestBody SubscriptionPaymentRequest request) {
        SubscriptionPaymentUseCase.SubscriptionResult result = subscriptionPaymentUseCase.subscribe(
                SubscriptionPaymentMapper.toDomain(request), request.getPaymentMethodId(), request.getPhoneNumber());
        SubscriptionPaymentResponse response = SubscriptionPaymentMapper.toResponse(result.subscriptionPayment());
        response.setClientSecret(result.clientSecret());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}/mobile-money-status")
    public ResponseEntity<SubscriptionMobileMoneyStatusResponse> getMobileMoneyStatus(@PathVariable UUID id) {
        TenantGuard.requireTenantAccess(subscriptionPaymentUseCase.findById(id).getTenantId());
        SubscriptionPaymentUseCase.MobileMoneyStatus status = subscriptionPaymentUseCase.checkMobileMoneyStatus(id);
        SubscriptionMobileMoneyStatusResponse response = new SubscriptionMobileMoneyStatusResponse();
        response.setSubscriptionId(status.subscriptionId());
        response.setStatus(status.status());
        response.setProvider(status.provider());
        response.setReference(status.reference());
        return ResponseEntity.ok(response);
    }
}
