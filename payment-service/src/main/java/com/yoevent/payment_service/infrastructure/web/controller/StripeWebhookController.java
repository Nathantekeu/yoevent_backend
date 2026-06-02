package com.yoevent.payment_service.infrastructure.web.controller;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.model.StripeObject;
import com.stripe.net.Webhook;
import com.yoevent.payment_service.infrastructure.persistence.entity.Payment;
import com.yoevent.payment_service.infrastructure.persistence.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.Optional;



@RestController
@RequestMapping("/api/v1/payments/webhook")
@Slf4j
@RequiredArgsConstructor
public class StripeWebhookController {

    private final PaymentRepository payment_repository;

    @Value("${stripe.webhook.secret:whsec_placeholder}")
    private String webhookSecret;

    /**
     * Stripe sends all webhook events here. We verify the signature then
     * update our payment records accordingly.
     */
    @PostMapping
    public ResponseEntity<String> handleWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sig_header) {

        Event event;
        try {
            event = Webhook.constructEvent(payload, sig_header, webhookSecret);
        } catch (SignatureVerificationException e) {
            log.warn("Invalid Stripe webhook signature: {}", e.getMessage());
            return ResponseEntity.badRequest().body("Invalid signature");
        } catch (Exception e) {
            log.error("Failed to parse Stripe webhook payload", e);
            return ResponseEntity.badRequest().body("Invalid payload");
        }

        log.info("Received Stripe webhook: {}", event.getType());

        switch (event.getType()) {
            case "payment_intent.succeeded" -> handlePaymentIntentSucceeded(event);
            case "payment_intent.payment_failed" -> handlePaymentIntentFailed(event);
            case "payment_intent.canceled" -> handlePaymentIntentCanceled(event);
            default -> log.debug("Unhandled Stripe event type: {}", event.getType());
        }

        return ResponseEntity.ok("Received");
    }

    private void handlePaymentIntentSucceeded(Event event) {
        extractPaymentIntent(event).ifPresent(intent -> {
            payment_repository.findByProviderReference(intent.getId()).ifPresent(payment -> {
                payment.setStatus("SUCCESSFUL");
                payment.setPaidAt(LocalDateTime.now());
                payment_repository.save(payment);
                log.info("Payment {} marked SUCCESSFUL via webhook", payment.getPaymentId());
            });
        });
    }

    private void handlePaymentIntentFailed(Event event) {
        extractPaymentIntent(event).ifPresent(intent ->
            payment_repository.findByProviderReference(intent.getId()).ifPresent(payment -> {
                payment.setStatus("FAILED");
                payment_repository.save(payment);
                log.info("Payment {} marked FAILED via webhook", payment.getPaymentId());
            })
        );
    }

    private void handlePaymentIntentCanceled(Event event) {
        extractPaymentIntent(event).ifPresent(intent ->
            payment_repository.findByProviderReference(intent.getId()).ifPresent(payment -> {
                payment.setStatus("CANCELLED");
                payment_repository.save(payment);
                log.info("Payment {} marked CANCELLED via webhook", payment.getPaymentId());
            })
        );
    }

    private Optional<PaymentIntent> extractPaymentIntent(Event event) {
        try {
            StripeObject obj = event.getDataObjectDeserializer()
                    .deserializeUnsafe();
            if (obj instanceof PaymentIntent intent) {
                return Optional.of(intent);
            }
        } catch (Exception e) {
            log.error("Failed to deserialize PaymentIntent from event {}", event.getId(), e);
        }
        return Optional.empty();
    }
}