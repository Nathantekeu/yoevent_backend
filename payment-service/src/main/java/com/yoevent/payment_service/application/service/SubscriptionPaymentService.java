package com.yoevent.payment_service.application.service;

import com.yoevent.payment_service.infrastructure.web.dto.SubscriptionPaymentRequest;
import com.yoevent.payment_service.infrastructure.web.dto.SubscriptionPaymentResponse;
import com.yoevent.payment_service.infrastructure.persistence.entity.SubscriptionPayment;
import com.yoevent.payment_service.infrastructure.web.mapper.SubscriptionPaymentMapper;
import com.yoevent.payment_service.infrastructure.persistence.repository.SubscriptionPaymentRepository;
import com.yoevent.payment_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.payment_service.infrastructure.exception.BadRequestException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;



@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionPaymentService {

    private final SubscriptionPaymentRepository repository;

    @org.springframework.beans.factory.annotation.Value("${stripe.api.key}")
    private String stripeApiKey;

    public List<SubscriptionPaymentResponse> findByTenantId(UUID tenantId) {
        return repository.findByTenantId(tenantId).stream()
                .map(SubscriptionPaymentMapper::toDto)
                .collect(Collectors.toList());
    }

    public SubscriptionPaymentResponse subscribe(SubscriptionPaymentRequest request) {
        SubscriptionPayment entity = SubscriptionPaymentMapper.toEntity(request);
        String clientSecret = null;

        if ("stripe".equalsIgnoreCase(request.getProvider())) {
            boolean is_mock_stripe = stripeApiKey == null || 
                                   stripeApiKey.trim().isEmpty() || 
                                   "mock_key".equalsIgnoreCase(stripeApiKey);

            if (is_mock_stripe) {
                log.warn("Stripe API key is empty or mock. Simulating Stripe Subscription...");
                entity.setStripeCustomerId("mock_cus_" + UUID.randomUUID().toString().substring(0, 8));
                entity.setStripeSubscriptionId("mock_sub_" + UUID.randomUUID().toString().substring(0, 8));
                entity.setStatus("ACTIVE");
                entity.setCurrentPeriodStart(java.time.LocalDateTime.now());
                entity.setCurrentPeriodEnd(java.time.LocalDateTime.now().plusMonths(1));
                clientSecret = "mock_client_secret_" + UUID.randomUUID().toString();
            } else {
                try {
                    com.stripe.Stripe.apiKey = stripeApiKey;

                    // 1. Create or retrieve Customer (In a real app, you'd lookup existing customer by email/tenant)
                    com.stripe.param.CustomerCreateParams customer_params = com.stripe.param.CustomerCreateParams.builder()
                        .putMetadata("tenantId", request.getTenantId().toString())
                        .build();
                    com.stripe.model.Customer customer = com.stripe.model.Customer.create(customer_params);
                    entity.setStripeCustomerId(customer.getId());

                    // 2. Attach payment method if provided
                    if (request.getPaymentMethodId() != null && !request.getPaymentMethodId().isEmpty()) {
                        com.stripe.model.PaymentMethod pm = com.stripe.model.PaymentMethod.retrieve(request.getPaymentMethodId());
                        pm.attach(com.stripe.param.PaymentMethodAttachParams.builder().setCustomer(customer.getId()).build());
                        
                        com.stripe.param.CustomerUpdateParams update_params = com.stripe.param.CustomerUpdateParams.builder()
                            .setInvoiceSettings(
                                com.stripe.param.CustomerUpdateParams.InvoiceSettings.builder()
                                    .setDefaultPaymentMethod(request.getPaymentMethodId())
                                    .build()
                            ).build();
                        customer.update(update_params);
                    }

                    // 3. Create Subscription
                    // Note: In a real system, you'd look up the Stripe Price ID based on the planId.
                    // For this implementation, we will assume there's a mapping or we create a price on the fly (less ideal).
                    // As a placeholder, assuming you need a valid price ID here. 
                    // To handle dynamic amounts as requested by the entity without a pre-existing Stripe Price:
                    com.stripe.param.PriceCreateParams price_params = com.stripe.param.PriceCreateParams.builder()
                        .setCurrency(request.getCurrency().toLowerCase())
                        .setUnitAmount(request.getAmount().multiply(new java.math.BigDecimal(100)).longValue())
                        .setRecurring(com.stripe.param.PriceCreateParams.Recurring.builder().setInterval(com.stripe.param.PriceCreateParams.Recurring.Interval.MONTH).build())
                        .setProductData(com.stripe.param.PriceCreateParams.ProductData.builder().setName("Plan " + request.getPlanId()).build())
                        .build();
                    com.stripe.model.Price price = com.stripe.model.Price.create(price_params);

                    com.stripe.param.SubscriptionCreateParams sub_params = com.stripe.param.SubscriptionCreateParams.builder()
                        .setCustomer(customer.getId())
                        .addItem(com.stripe.param.SubscriptionCreateParams.Item.builder()
                            .setPrice(price.getId())
                            .build()
                        )
                        .addAllExpand(java.util.Arrays.asList("latest_invoice.payment_intent"))
                        .build();

                    com.stripe.model.Subscription subscription = com.stripe.model.Subscription.create(sub_params);
                    entity.setStripeSubscriptionId(subscription.getId());
                    
                    if ("active".equals(subscription.getStatus())) {
                        entity.setStatus("ACTIVE");
                    } else if ("incomplete".equals(subscription.getStatus())) {
                        entity.setStatus("INCOMPLETE");
                        // Return client secret to complete payment
                        if (subscription.getLatestInvoiceObject() != null && subscription.getLatestInvoiceObject().getPaymentIntentObject() != null) {
                            clientSecret = subscription.getLatestInvoiceObject().getPaymentIntentObject().getClientSecret();
                        }
                    } else {
                        entity.setStatus(subscription.getStatus().toUpperCase());
                    }

                    entity.setCurrentPeriodStart(java.time.LocalDateTime.ofEpochSecond(subscription.getCurrentPeriodStart(), 0, java.time.ZoneOffset.UTC));
                    entity.setCurrentPeriodEnd(java.time.LocalDateTime.ofEpochSecond(subscription.getCurrentPeriodEnd(), 0, java.time.ZoneOffset.UTC));

                } catch (Exception e) {
                    log.error("Stripe integration failed during subscription creation", e);
                    throw new BadRequestException("Stripe error: " + e.getMessage());
                }
            }
        }

        SubscriptionPayment saved_entity = repository.save(entity);
        SubscriptionPaymentResponse response = SubscriptionPaymentMapper.toDto(saved_entity);
        response.setClientSecret(clientSecret);
        return response;
    }

    public SubscriptionPaymentResponse findById(UUID id) {
        SubscriptionPayment entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with id: " + id));
        return SubscriptionPaymentMapper.toDto(entity);
    }
}