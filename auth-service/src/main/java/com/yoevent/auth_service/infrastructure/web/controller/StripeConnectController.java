package com.yoevent.auth_service.infrastructure.web.controller;

import com.stripe.model.Account;
import com.stripe.model.AccountLink;
import com.stripe.param.AccountCreateParams;
import com.stripe.param.AccountLinkCreateParams;
import com.yoevent.auth_service.infrastructure.persistence.entity.Tenant;
import com.yoevent.auth_service.infrastructure.persistence.repository.TenantRepository;
import com.yoevent.auth_service.infrastructure.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

/**
 * Manages Stripe Express Connected Accounts for tenant/organiser onboarding.
 *
 * Flow:
 *  1. POST /api/v1/tenants/{id}/stripe/connect  — creates (or resumes) an Express account and returns the Stripe-hosted onboarding URL.
 *  2. Organiser completes KYC on Stripe's hosted page; Stripe redirects to return_url.
 *  3. GET  /api/v1/tenants/{id}/stripe/status   — polls Stripe live to confirm charges are enabled.
 */
@RestController
@RequestMapping("/api/v1/tenants/{id}/stripe")
@RequiredArgsConstructor
@Slf4j
public class StripeConnectController {

    private final TenantRepository tenantRepository;

    @Value("${frontend.url}")
    private String frontendUrl;

    @PostMapping("/connect")
    public ResponseEntity<Map<String, String>> connect(@PathVariable UUID id) {
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found: " + id));

        try {
            String accountId = tenant.getStripeAccountId();

            if (accountId == null || accountId.isBlank()) {
                Account account = Account.create(
                        AccountCreateParams.builder()
                                .setType(AccountCreateParams.Type.EXPRESS)
                                .putMetadata("tenantId", id.toString())
                                .putMetadata("tenantName", tenant.getName() != null ? tenant.getName() : "")
                                .build()
                );
                accountId = account.getId();
                tenant.setStripeAccountId(accountId);
                tenant.setStripeOnboardingComplete(false);
                tenantRepository.save(tenant);
                log.info("Created Stripe Express account {} for tenant {}", accountId, id);
            }

            AccountLink link = AccountLink.create(
                    AccountLinkCreateParams.builder()
                            .setAccount(accountId)
                            .setReturnUrl(frontendUrl + "/admin/seo?stripe_return=success")
                            .setRefreshUrl(frontendUrl + "/admin/seo?stripe_return=refresh")
                            .setType(AccountLinkCreateParams.Type.ACCOUNT_ONBOARDING)
                            .build()
            );

            return ResponseEntity.ok(Map.of(
                    "accountId", accountId,
                    "onboardingUrl", link.getUrl()
            ));
        } catch (Exception e) {
            log.error("Stripe Connect onboarding failed for tenant {}: {}", id, e.getMessage());
            throw new RuntimeException("Stripe Connect error: " + e.getMessage());
        }
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status(@PathVariable UUID id) {
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found: " + id));

        String accountId = tenant.getStripeAccountId();
        if (accountId == null || accountId.isBlank()) {
            return ResponseEntity.ok(Map.of("connected", false));
        }

        try {
            Account account = Account.retrieve(accountId);

            boolean chargesEnabled    = Boolean.TRUE.equals(account.getChargesEnabled());
            boolean payoutsEnabled    = Boolean.TRUE.equals(account.getPayoutsEnabled());
            boolean detailsSubmitted  = Boolean.TRUE.equals(account.getDetailsSubmitted());
            boolean fullyOnboarded    = chargesEnabled && detailsSubmitted;

            if (fullyOnboarded && !Boolean.TRUE.equals(tenant.getStripeOnboardingComplete())) {
                tenant.setStripeOnboardingComplete(true);
                tenantRepository.save(tenant);
                log.info("Tenant {} Stripe account {} is now fully onboarded", id, accountId);
            }

            return ResponseEntity.ok(Map.of(
                    "connected",          true,
                    "accountId",          accountId,
                    "chargesEnabled",     chargesEnabled,
                    "payoutsEnabled",     payoutsEnabled,
                    "detailsSubmitted",   detailsSubmitted,
                    "onboardingComplete", fullyOnboarded
            ));
        } catch (Exception e) {
            log.error("Failed to retrieve Stripe account status for tenant {}: {}", id, e.getMessage());
            return ResponseEntity.ok(Map.of(
                    "connected",  true,
                    "accountId",  accountId,
                    "error",      "Could not verify account status with Stripe: " + e.getMessage()
            ));
        }
    }
}
