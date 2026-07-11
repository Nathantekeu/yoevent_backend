package com.yoevent.payment_service.application.service;

import com.yoevent.events.SubscriptionPaymentSuccessfulEvent;
import com.yoevent.payment_service.domain.model.SubscriptionPayment;
import com.yoevent.payment_service.domain.port.in.SubscriptionPaymentUseCase;
import com.yoevent.payment_service.domain.port.out.AuthServicePort;
import com.yoevent.payment_service.domain.port.out.EventPublisherPort;
import com.yoevent.payment_service.domain.port.out.SubscriptionPaymentRepositoryPort;
import com.yoevent.payment_service.infrastructure.exception.BadRequestException;
import com.yoevent.payment_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.payment_service.infrastructure.web.dto.CampayInitiateResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionPaymentService implements SubscriptionPaymentUseCase {

    private final SubscriptionPaymentRepositoryPort repository;
    private final AuthServicePort authServicePort;
    private final EventPublisherPort eventPublisher;
    private final CampayService campayService;

    @Value("${stripe.api.key}")
    private String stripeApiKey;

    @Override
    public List<SubscriptionPayment> findByTenantId(UUID tenantId) {
        return repository.findByTenantId(tenantId);
    }

    @Override
    public SubscriptionPayment findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with id: " + id));
    }

    @Override
    public SubscriptionResult subscribe(SubscriptionPayment subscriptionPayment, String paymentMethodId, String phoneNumber) {
        String clientSecret = null;
        String provider = subscriptionPayment.getProvider() != null ? subscriptionPayment.getProvider().toLowerCase() : "";

        if ("stripe".equals(provider)) {
            clientSecret = handleStripeSubscription(subscriptionPayment, paymentMethodId);
        } else if (isMobileMoneyProvider(provider)) {
            handleMobileMoneySubscription(subscriptionPayment, phoneNumber);
        }

        SubscriptionPayment saved = repository.save(subscriptionPayment);

        if ("ACTIVE".equalsIgnoreCase(saved.getStatus())) {
            activateTenantPlan(saved);
        }

        return new SubscriptionResult(saved, clientSecret);
    }

    @Override
    public MobileMoneyStatus checkMobileMoneyStatus(UUID id) {
        SubscriptionPayment subscription = findById(id);
        String provider = subscription.getProvider() != null ? subscription.getProvider().toLowerCase() : "";

        if (subscription.getProviderReference() != null
                && "PENDING".equalsIgnoreCase(subscription.getStatus())
                && isMobileMoneyProvider(provider)) {
            try {
                Map<String, Object> campayStatus = campayService.getTransactionStatus(subscription.getProviderReference());
                String campayState = (String) campayStatus.get("status");
                if ("SUCCESSFUL".equalsIgnoreCase(campayState)) {
                    subscription.setStatus("ACTIVE");
                    subscription.setCurrentPeriodStart(LocalDateTime.now());
                    subscription.setCurrentPeriodEnd(LocalDateTime.now().plusMonths(1));
                    subscription = repository.save(subscription);
                    activateTenantPlan(subscription);
                    log.info("Subscription {} transitioned PENDING -> ACTIVE via Campay poll", subscription.getId());
                } else if ("FAILED".equalsIgnoreCase(campayState)) {
                    subscription.setStatus("FAILED");
                    subscription = repository.save(subscription);
                    log.info("Subscription {} transitioned PENDING -> FAILED via Campay poll", subscription.getId());
                }
            } catch (Exception e) {
                log.warn("Could not check Campay status for subscription {}: {}", id, e.getMessage());
            }
        }

        return new MobileMoneyStatus(subscription.getId(), subscription.getStatus(),
                subscription.getProvider(), subscription.getProviderReference());
    }

    private boolean isMobileMoneyProvider(String provider) {
        return provider.contains("momo") || provider.contains("mtn")
                || provider.contains("orange") || provider.contains("campay");
    }

    private void handleMobileMoneySubscription(SubscriptionPayment entity, String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new BadRequestException("Phone number is required for Mobile Money subscription payments");
        }
        String currency = entity.getCurrency() != null ? entity.getCurrency().toUpperCase() : "XAF";
        CampayInitiateResponse response = campayService.initiatePayment(
                phoneNumber, entity.getAmount(), currency,
                UUID.randomUUID().toString(), "YoEvent plan subscription");
        entity.setProviderReference(response.getReference());
        entity.setStatus("PENDING");
    }

    private void activateTenantPlan(SubscriptionPayment saved) {
        try {
            authServicePort.upgradeTenantPlan(saved.getTenantId(), saved.getPlanId());
            log.info("Successfully updated tenant plan in auth-service for tenant {}", saved.getTenantId());
        } catch (Exception e) {
            log.error("Failed to update tenant plan in auth-service for tenant {}", saved.getTenantId(), e);
        }

        eventPublisher.publishSubscriptionPaymentSuccessful(SubscriptionPaymentSuccessfulEvent.builder()
                .tenantId(saved.getTenantId().toString())
                .planId(saved.getPlanId().toString())
                .amount(saved.getAmount())
                .currency(saved.getCurrency())
                .status("ACTIVE")
                .build());
    }

    private String handleStripeSubscription(SubscriptionPayment entity, String paymentMethodId) {
        boolean isMockStripe = stripeApiKey == null
                || stripeApiKey.trim().isEmpty()
                || "mock_key".equalsIgnoreCase(stripeApiKey);

        if (isMockStripe) {
            log.warn("Stripe API key is empty or mock. Simulating Stripe Subscription...");
            entity.setStripeCustomerId("mock_cus_" + UUID.randomUUID().toString().substring(0, 8));
            entity.setStripeSubscriptionId("mock_sub_" + UUID.randomUUID().toString().substring(0, 8));
            entity.setStatus("ACTIVE");
            entity.setCurrentPeriodStart(java.time.LocalDateTime.now());
            entity.setCurrentPeriodEnd(java.time.LocalDateTime.now().plusMonths(1));
            return "mock_client_secret_" + UUID.randomUUID();
        }

        try {
            com.stripe.Stripe.apiKey = stripeApiKey;

            com.stripe.param.CustomerCreateParams customerParams = com.stripe.param.CustomerCreateParams.builder()
                    .putMetadata("tenantId", entity.getTenantId().toString())
                    .build();
            com.stripe.model.Customer customer = com.stripe.model.Customer.create(customerParams);
            entity.setStripeCustomerId(customer.getId());

            if (paymentMethodId != null && !paymentMethodId.isEmpty()) {
                com.stripe.model.PaymentMethod pm = com.stripe.model.PaymentMethod.retrieve(paymentMethodId);
                pm = pm.attach(com.stripe.param.PaymentMethodAttachParams.builder().setCustomer(customer.getId()).build());

                // Use the resolved PaymentMethod's real ID, not the raw input: Stripe test
                // shorthand tokens (e.g. "pm_card_visa") resolve to a different concrete ID
                // on attach, and setting default_payment_method to the original alias fails.
                customer.update(com.stripe.param.CustomerUpdateParams.builder()
                        .setInvoiceSettings(
                                com.stripe.param.CustomerUpdateParams.InvoiceSettings.builder()
                                        .setDefaultPaymentMethod(pm.getId())
                                        .build())
                        .build());
            }

            String currency = entity.getCurrency().toLowerCase();
            long unitAmount = toStripeUnitAmount(entity.getAmount(), currency);

            com.stripe.param.PriceCreateParams priceParams = com.stripe.param.PriceCreateParams.builder()
                    .setCurrency(currency)
                    .setUnitAmount(unitAmount)
                    .setRecurring(com.stripe.param.PriceCreateParams.Recurring.builder()
                            .setInterval(com.stripe.param.PriceCreateParams.Recurring.Interval.MONTH).build())
                    .setProductData(com.stripe.param.PriceCreateParams.ProductData.builder()
                            .setName("Plan " + entity.getPlanId()).build())
                    .build();
            com.stripe.model.Price price = com.stripe.model.Price.create(priceParams);

            com.stripe.param.SubscriptionCreateParams subParams = com.stripe.param.SubscriptionCreateParams.builder()
                    .setCustomer(customer.getId())
                    .addItem(com.stripe.param.SubscriptionCreateParams.Item.builder()
                            .setPrice(price.getId())
                            .build())
                    .addAllExpand(Arrays.asList("latest_invoice.payment_intent"))
                    .build();

            com.stripe.model.Subscription subscription = com.stripe.model.Subscription.create(subParams);
            entity.setStripeSubscriptionId(subscription.getId());

            if ("active".equals(subscription.getStatus())) {
                entity.setStatus("ACTIVE");
            } else if ("incomplete".equals(subscription.getStatus())) {
                entity.setStatus("INCOMPLETE");
            } else {
                entity.setStatus(subscription.getStatus().toUpperCase());
            }

            entity.setCurrentPeriodStart(java.time.LocalDateTime.ofEpochSecond(
                    subscription.getCurrentPeriodStart(), 0, java.time.ZoneOffset.UTC));
            entity.setCurrentPeriodEnd(java.time.LocalDateTime.ofEpochSecond(
                    subscription.getCurrentPeriodEnd(), 0, java.time.ZoneOffset.UTC));

            if ("incomplete".equals(subscription.getStatus())
                    && subscription.getLatestInvoiceObject() != null
                    && subscription.getLatestInvoiceObject().getPaymentIntentObject() != null) {
                return subscription.getLatestInvoiceObject().getPaymentIntentObject().getClientSecret();
            }
            return null;
        } catch (Exception e) {
            log.error("Stripe integration failed during subscription creation", e);
            throw new BadRequestException("Stripe error: " + e.getMessage());
        }
    }

    /** Stripe zero-decimal currencies (e.g. XAF) are already in the smallest unit. */
    private long toStripeUnitAmount(java.math.BigDecimal amount, String currency) {
        if (amount == null) {
            return 0L;
        }
        boolean zeroDecimal = java.util.Set.of(
                "bif", "clp", "djf", "gnf", "jpy", "kmf", "krw", "mga", "pyg", "rwf",
                "ugx", "vnd", "vuv", "xaf", "xof", "xpf"
        ).contains(currency.toLowerCase());
        return zeroDecimal
                ? amount.longValue()
                : amount.multiply(new java.math.BigDecimal(100)).longValue();
    }
}
