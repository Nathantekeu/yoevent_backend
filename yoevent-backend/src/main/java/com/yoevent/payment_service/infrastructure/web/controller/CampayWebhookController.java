package com.yoevent.payment_service.infrastructure.web.controller;

import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.SignedJWT;
import com.yoevent.payment_service.domain.port.in.CampayWebhookUseCase;
import com.yoevent.payment_service.infrastructure.web.dto.CampayWebhookPayload;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.Date;

@RestController
@RequestMapping("/api/v1/payments/webhook")
@Slf4j
@RequiredArgsConstructor
public class CampayWebhookController {

    private final CampayWebhookUseCase campayWebhookUseCase;

    @Value("${campay.webhook-key:}")
    private String webhookKey;

    @PostMapping("/campay")
    public ResponseEntity<String> handleWebhook(@RequestBody CampayWebhookPayload payload) {
        if (!isValidSignature(payload.getSignature())) {
            log.warn("Rejected Campay webhook with invalid/missing signature (reference={})", payload.getReference());
            return ResponseEntity.badRequest().body("Invalid signature");
        }

        log.info("Received Campay webhook: reference={}, status={}, endpoint={}",
                payload.getReference(), payload.getStatus(), payload.getEndpoint());

        campayWebhookUseCase.handleTransactionUpdate(payload.getReference());

        return ResponseEntity.ok("Received");
    }

    /**
     * Campay signs webhook payloads (and transaction status responses) with an HS256 JWT
     * in the "signature" field, keyed by the app's Webhook Key (raw UTF-8 bytes — verified
     * directly against a real Campay signature). We check the signature is valid, unexpired,
     * and originates from Campay.
     */
    private boolean isValidSignature(String signatureJwt) {
        if (signatureJwt == null || signatureJwt.isBlank()) {
            return false;
        }
        if (webhookKey == null || webhookKey.isBlank()) {
            log.error("Campay webhook key is not configured — rejecting webhook");
            return false;
        }
        try {
            SignedJWT jwt = SignedJWT.parse(signatureJwt);
            if (!jwt.verify(new MACVerifier(webhookKey.getBytes(StandardCharsets.UTF_8)))) {
                return false;
            }
            Date expiration = jwt.getJWTClaimsSet().getExpirationTime();
            if (expiration == null || expiration.before(new Date())) {
                return false;
            }
            return "CamPay".equalsIgnoreCase(jwt.getJWTClaimsSet().getStringClaim("source"));
        } catch (Exception e) {
            log.warn("Failed to verify Campay webhook signature: {}", e.getMessage());
            return false;
        }
    }
}
