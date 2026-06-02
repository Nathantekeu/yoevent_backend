package com.yoevent.payment_service.application.service;

import com.yoevent.payment_service.infrastructure.web.dto.PaymentRequest;
import com.yoevent.payment_service.infrastructure.web.dto.PaymentResponse;
import com.yoevent.payment_service.infrastructure.web.dto.MobileMoneyStatusResponse;
import com.yoevent.payment_service.infrastructure.web.dto.CampayInitiateResponse;
import com.yoevent.payment_service.infrastructure.persistence.entity.Payment;
import com.yoevent.payment_service.infrastructure.web.mapper.PaymentMapper;
import com.yoevent.payment_service.infrastructure.persistence.repository.PaymentRepository;
import com.yoevent.payment_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.payment_service.infrastructure.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;



@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository repository;
    private final RestTemplate restTemplate;
    private final CampayService campayService;

    @Value("${services.auth.url}")
    private String authServiceUrl;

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

    public List<PaymentResponse> findByOrderId(UUID orderId) {
        return repository.findByOrderId(orderId).stream()
                .map(PaymentMapper::toDto)
                .collect(Collectors.toList());
    }

    public PaymentResponse findById(UUID id) {
        Payment entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));

        // Sync status with Stripe if it is still PENDING and is a real Stripe intent
        if ("stripe".equalsIgnoreCase(entity.getProvider()) &&
            "PENDING".equalsIgnoreCase(entity.getStatus()) &&
            entity.getProviderReference() != null &&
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
            try {
                if (request.getProviderReference() != null && !request.getProviderReference().trim().isEmpty()) {
                    // Retrieve and verify an existing PaymentIntent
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
                    // Create a new PaymentIntent
                    long amount_in_cents = request.getAmount().multiply(new BigDecimal(100)).longValue();
                    String currency = request.getCurrency() != null ? request.getCurrency().toLowerCase() : "usd";

                    com.stripe.param.PaymentIntentCreateParams.Builder params_builder =
                        com.stripe.param.PaymentIntentCreateParams.builder()
                            .setAmount(amount_in_cents)
                            .setCurrency(currency)
                            .putMetadata("orderId", request.getOrderId() != null ? request.getOrderId().toString() : "")
                            .putMetadata("tenantId", request.getTenantId() != null ? request.getTenantId().toString() : "")
                            .setAutomaticPaymentMethods(
                                com.stripe.param.PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                    .setEnabled(true)
                                    .build()
                            );

                    // Use Stripe Connect destination charge if the organiser has a Connected Account
                    String connected_account_id = getConnectedAccountId(request.getTenantId());
                    if (connected_account_id != null && request.getApplicationFeeAmount() != null
                            && request.getApplicationFeeAmount().compareTo(BigDecimal.ZERO) > 0) {
                        long fee_in_cents = request.getApplicationFeeAmount()
                                .multiply(new BigDecimal(100)).longValue();
                        params_builder
                            .setApplicationFeeAmount(fee_in_cents)
                            .setTransferData(
                                com.stripe.param.PaymentIntentCreateParams.TransferData.builder()
                                    .setDestination(connected_account_id)
                                    .build()
                            );
                        log.info("Destination charge to {} with application fee {} cents",
                                connected_account_id, fee_in_cents);
                    }

                    com.stripe.model.PaymentIntent intent = com.stripe.model.PaymentIntent.create(params_builder.build());
                    entity.setProviderReference(intent.getId());
                    entity.setStatus("PENDING");
                    clientSecret = intent.getClientSecret();
                }
            } catch (Exception e) {
                log.error("Stripe integration failed during payment creation", e);
                throw new BadRequestException("Stripe error: " + e.getMessage());
            }
        }

        if ("mtn_mobile_money".equalsIgnoreCase(request.getProvider())
                || "orange_money".equalsIgnoreCase(request.getProvider())) {
            try {
                String phone = request.getPhoneNumber();
                if (phone == null || phone.isBlank()) {
                    throw new BadRequestException("Phone number is required for mobile money payments");
                }
                String currency = request.getCurrency() != null ? request.getCurrency().toUpperCase() : "XAF";
                CampayInitiateResponse campayResponse = campayService.initiatePayment(
                        phone, request.getAmount(), currency,
                        entity.getPaymentId() != null ? entity.getPaymentId().toString() : java.util.UUID.randomUUID().toString(),
                        "YoEvent ticket purchase");
                entity.setProviderReference(campayResponse.getReference());
                entity.setStatus("PENDING");
            } catch (BadRequestException e) {
                throw e;
            } catch (Exception e) {
                log.error("Campay mobile money initiation failed", e);
                throw new BadRequestException("Mobile money error: " + e.getMessage());
            }
        }

        Payment saved_entity = repository.save(entity);
        PaymentResponse response = PaymentMapper.toDto(saved_entity);
        response.setClientSecret(clientSecret);
        return response;
    }

    public MobileMoneyStatusResponse checkMobileMoneyStatus(java.util.UUID paymentId) {
        Payment entity = repository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + paymentId));

        String provider = entity.getProvider() != null ? entity.getProvider().toLowerCase() : "";
        if (entity.getProviderReference() != null && "PENDING".equalsIgnoreCase(entity.getStatus())
                && (provider.contains("mtn") || provider.contains("orange"))) {
            try {
                Map<String, Object> campayStatus = campayService.getTransactionStatus(entity.getProviderReference());
                String campayState = (String) campayStatus.get("status");
                if ("SUCCESSFUL".equals(campayState)) {
                    entity.setStatus("SUCCESSFUL");
                    entity.setPaidAt(java.time.LocalDateTime.now());
                    entity = repository.save(entity);
                } else if ("FAILED".equals(campayState)) {
                    entity.setStatus("FAILED");
                    entity = repository.save(entity);
                }
            } catch (Exception e) {
                log.warn("Could not check Campay status for payment {}: {}", paymentId, e.getMessage());
            }
        }

        MobileMoneyStatusResponse status = new MobileMoneyStatusResponse();
        status.setPaymentId(entity.getPaymentId());
        status.setStatus(entity.getStatus());
        status.setProvider(entity.getProvider());
        status.setReference(entity.getProviderReference());
        return status;
    }

    /** Looks up the tenant's Stripe Connected Account ID from auth-service. Returns null if not found or not onboarded. */
    private String getConnectedAccountId(UUID tenantId) {
        if (tenantId == null) return null;
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> tenant = restTemplate.getForObject(
                    authServiceUrl + "/api/v1/tenants/" + tenantId, Map.class);
            if (tenant == null) return null;
            Object accountId = tenant.get("stripeAccountId");
            Object onboarded = tenant.get("stripeOnboardingComplete");
            if (accountId == null || accountId.toString().isBlank()) return null;
            if (!Boolean.TRUE.equals(onboarded)) {
                log.debug("Tenant {} has Stripe account {} but onboarding not complete — using direct charge", tenantId, accountId);
                return null;
            }
            return accountId.toString();
        } catch (Exception e) {
            log.warn("Could not fetch Stripe account for tenant {}: {}", tenantId, e.getMessage());
            return null;
        }
    }

    public PaymentResponse update(UUID id, PaymentRequest request) {
        Payment existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));
        
        Payment updated_entity = PaymentMapper.toEntity(request);
        updated_entity.setPaymentId(id);
        
        return PaymentMapper.toDto(repository.save(updated_entity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Payment not found with id: " + id);
        }
        repository.deleteById(id);
    }
}