package com.yoevent.payment_service.controller;

import com.yoevent.payment_service.dto.SubscriptionPaymentRequest;
import com.yoevent.payment_service.dto.SubscriptionPaymentResponse;
import com.yoevent.payment_service.service.SubscriptionPaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
public class SubscriptionPaymentController {

    private final SubscriptionPaymentService subscriptionPaymentService;

    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<List<SubscriptionPaymentResponse>> getSubscriptionsByTenant(@PathVariable UUID tenantId) {
        return ResponseEntity.ok(subscriptionPaymentService.findByTenantId(tenantId));
    }

    @PostMapping
    public ResponseEntity<SubscriptionPaymentResponse> createSubscription(@Valid @RequestBody SubscriptionPaymentRequest request) {
        return new ResponseEntity<>(subscriptionPaymentService.subscribe(request), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubscriptionPaymentResponse> getSubscriptionById(@PathVariable UUID id) {
        return ResponseEntity.ok(subscriptionPaymentService.findById(id));
    }
}
