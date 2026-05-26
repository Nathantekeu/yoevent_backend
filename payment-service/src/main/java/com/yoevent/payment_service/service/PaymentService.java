package com.yoevent.payment_service.service;

import com.yoevent.payment_service.dto.PaymentRequest;
import com.yoevent.payment_service.dto.PaymentResponse;
import com.yoevent.payment_service.entity.Payment;
import com.yoevent.payment_service.mapper.PaymentMapper;
import com.yoevent.payment_service.repository.PaymentRepository;
import com.yoevent.payment_service.exception.ResourceNotFoundException;
import com.yoevent.payment_service.exception.BadRequestException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository repository;

    @org.springframework.beans.factory.annotation.Value("${stripe.api.key}")
    private String stripeApiKey;

    public List<PaymentResponse> findAll() {
        return repository.findAll().stream()
                .map(PaymentMapper::toDto)
                .collect(Collectors.toList());
    }

    public List<PaymentResponse> findByTenantId(UUID tenantId) {
        return repository.findByTenantId(tenantId).stream()
                .map(PaymentMapper::toDto)
                .collect(Collectors.toList());
    }

    public PaymentResponse findById(UUID id) {
        Payment entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));

        boolean isMockStripe = stripeApiKey == null || 
                               stripeApiKey.trim().isEmpty() || 
                               "mock_key".equalsIgnoreCase(stripeApiKey);

        // Sync status with Stripe if it is still PENDING and is a real Stripe intent
        if ("stripe".equalsIgnoreCase(entity.getProvider()) && 
            "PENDING".equalsIgnoreCase(entity.getStatus()) && 
            entity.getProviderReference() != null && 
            !isMockStripe && 
            entity.getProviderReference().startsWith("pi_")) {
            try {
                com.stripe.model.PaymentIntent intent = com.stripe.model.PaymentIntent.retrieve(entity.getProviderReference());
                if ("succeeded".equals(intent.getStatus())) {
                    entity.setStatus("SUCCESSFUL");
                    entity.setPaidAt(java.time.LocalDateTime.now());
                    entity = repository.save(entity);
                } else if ("canceled".equals(intent.getStatus())) {
                    entity.setStatus("FAILED");
                    entity = repository.save(entity);
                }
            } catch (Exception e) {
                log.error("Failed to retrieve PaymentIntent from Stripe for payment: {}", entity.getPaymentId(), e);
            }
        }

        return PaymentMapper.toDto(entity);
    }

    public PaymentResponse save(PaymentRequest request) {
        Payment entity = PaymentMapper.toEntity(request);
        if (entity.getOrderId() == null) {
            entity.setOrderId(UUID.randomUUID());
        }
        String clientSecret = null;

        if ("stripe".equalsIgnoreCase(request.getProvider())) {
            boolean isMockStripe = stripeApiKey == null || 
                                   stripeApiKey.trim().isEmpty() || 
                                   "mock_key".equalsIgnoreCase(stripeApiKey);

            if (isMockStripe) {
                log.warn("Stripe API key is empty or mock. Simulating Stripe checkout...");
                entity.setProviderReference(request.getProviderReference() != null && !request.getProviderReference().trim().isEmpty()
                        ? request.getProviderReference()
                        : "mock_ch_" + UUID.randomUUID().toString().substring(0, 8));
                entity.setStatus("SUCCESSFUL");
                entity.setPaidAt(java.time.LocalDateTime.now());
                clientSecret = "mock_client_secret_" + UUID.randomUUID().toString();
            } else {
                try {
                    if (request.getProviderReference() != null && !request.getProviderReference().trim().isEmpty()) {
                        if (request.getProviderReference().startsWith("pi_")) {
                            // Real Stripe PaymentIntent, verify status
                            com.stripe.model.PaymentIntent intent = com.stripe.model.PaymentIntent.retrieve(request.getProviderReference());
                            entity.setProviderReference(intent.getId());
                            if ("succeeded".equals(intent.getStatus())) {
                                entity.setStatus("SUCCESSFUL");
                                entity.setPaidAt(java.time.LocalDateTime.now());
                            } else if ("canceled".equals(intent.getStatus())) {
                                entity.setStatus("FAILED");
                            } else {
                                entity.setStatus("PENDING");
                            }
                            clientSecret = intent.getClientSecret();
                        } else {
                            // Client-side simulated mock reference (e.g. starting with "ch_")
                            entity.setProviderReference(request.getProviderReference());
                            entity.setStatus("SUCCESSFUL");
                            entity.setPaidAt(java.time.LocalDateTime.now());
                        }
                    } else {
                        // Create new PaymentIntent in Stripe
                        long amountInCents = request.getAmount().multiply(new BigDecimal(100)).longValue();
                        String currency = request.getCurrency() != null ? request.getCurrency().toLowerCase() : "usd";

                        com.stripe.param.PaymentIntentCreateParams params =
                            com.stripe.param.PaymentIntentCreateParams.builder()
                                .setAmount(amountInCents)
                                .setCurrency(currency)
                                .putMetadata("orderId", request.getOrderId() != null ? request.getOrderId().toString() : "")
                                .putMetadata("tenantId", request.getTenantId() != null ? request.getTenantId().toString() : "")
                                .setAutomaticPaymentMethods(
                                    com.stripe.param.PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                        .setEnabled(true)
                                        .build()
                                )
                                .build();

                        com.stripe.model.PaymentIntent intent = com.stripe.model.PaymentIntent.create(params);
                        entity.setProviderReference(intent.getId());
                        entity.setStatus("PENDING");
                        clientSecret = intent.getClientSecret();
                    }
                } catch (Exception e) {
                    log.error("Stripe integration failed during payment creation", e);
                    throw new BadRequestException("Stripe error: " + e.getMessage());
                }
            }
        }

        Payment savedEntity = repository.save(entity);
        PaymentResponse response = PaymentMapper.toDto(savedEntity);
        response.setClientSecret(clientSecret);
        return response;
    }

    public PaymentResponse update(UUID id, PaymentRequest request) {
        Payment existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));
        
        Payment updatedEntity = PaymentMapper.toEntity(request);
        updatedEntity.setPaymentId(id);
        
        return PaymentMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Payment not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
