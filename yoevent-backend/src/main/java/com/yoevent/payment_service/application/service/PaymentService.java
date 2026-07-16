package com.yoevent.payment_service.application.service;

import com.yoevent.payment_service.domain.model.Payment;
import com.yoevent.payment_service.domain.port.in.PaymentUseCase;
import com.yoevent.payment_service.domain.port.out.AuthServicePort;
import com.yoevent.payment_service.domain.port.out.PaymentRepositoryPort;
import com.yoevent.payment_service.infrastructure.exception.BadRequestException;
import com.yoevent.payment_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.payment_service.infrastructure.web.dto.CampayInitiateResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService implements PaymentUseCase {

    private final PaymentRepositoryPort repository;
    private final AuthServicePort authServicePort;
    private final CampayService campayService;

    @Override
    public List<Payment> findAll() {
        return repository.findAll();
    }

    @Override
    public List<Payment> findByTenantId(UUID tenantId) {
        return repository.findByTenantId(tenantId);
    }

    @Override
    public List<Payment> findByOrderId(UUID orderId) {
        return repository.findByOrderId(orderId);
    }

    @Override
    public List<Payment> findByUserId(UUID userId) {
        return repository.findByUserId(userId);
    }

    @Override
    public Payment findById(UUID id) {
        Payment payment = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));
        return syncStripeStatus(payment);
    }

    @Override
    public PaymentResult save(Payment payment, String phoneNumber, BigDecimal applicationFeeAmount) {
        if (payment.getOrderId() == null) {
            payment.setOrderId(UUID.randomUUID());
        }
        String clientSecret = null;

        if ("stripe".equalsIgnoreCase(payment.getProvider())) {
            clientSecret = handleStripePayment(payment, applicationFeeAmount);
        }

        if ("mtn_mobile_money".equalsIgnoreCase(payment.getProvider())
                || "orange_money".equalsIgnoreCase(payment.getProvider())) {
            handleMobileMoneyPayment(payment, phoneNumber);
        }

        Payment saved = repository.save(payment);
        return new PaymentResult(saved, clientSecret);
    }

    @Override
    public Payment update(UUID id, Payment payment) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));
        payment.setPaymentId(id);
        return repository.save(payment);
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Payment not found with id: " + id);
        }
        repository.deleteById(id);
    }

    @Override
    public Payment syncStripeStatus(Payment payment) {
        if ("stripe".equalsIgnoreCase(payment.getProvider())
                && "PENDING".equalsIgnoreCase(payment.getStatus())
                && payment.getProviderReference() != null
                && payment.getProviderReference().startsWith("pi_")) {
            try {
                com.stripe.model.PaymentIntent intent =
                        com.stripe.model.PaymentIntent.retrieve(payment.getProviderReference());
                if ("succeeded".equals(intent.getStatus())) {
                    payment.setStatus("SUCCESSFUL");
                    payment.setPaidAt(LocalDateTime.now());
                    return repository.save(payment);
                } else if ("canceled".equals(intent.getStatus())) {
                    payment.setStatus("FAILED");
                    return repository.save(payment);
                }
            } catch (Exception e) {
                log.error("Failed to retrieve PaymentIntent from Stripe for payment: {}", payment.getPaymentId(), e);
            }
        }
        return payment;
    }

    @Override
    public MobileMoneyStatus checkMobileMoneyStatus(UUID paymentId) {
        Payment payment = repository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + paymentId));

        String provider = payment.getProvider() != null ? payment.getProvider().toLowerCase() : "";
        if (payment.getProviderReference() != null && "PENDING".equalsIgnoreCase(payment.getStatus())
                && (provider.contains("mtn") || provider.contains("orange"))) {
            try {
                Map<String, Object> campayStatus = campayService.getTransactionStatus(payment.getProviderReference());
                String campayState = (String) campayStatus.get("status");
                if ("SUCCESSFUL".equals(campayState)) {
                    payment.setStatus("SUCCESSFUL");
                    payment.setPaidAt(LocalDateTime.now());
                    payment = repository.save(payment);
                } else if ("FAILED".equals(campayState)) {
                    payment.setStatus("FAILED");
                    payment = repository.save(payment);
                }
            } catch (Exception e) {
                log.warn("Could not check Campay status for payment {}: {}", paymentId, e.getMessage());
            }
        }

        return new MobileMoneyStatus(
                payment.getPaymentId(), payment.getStatus(), payment.getProvider(), payment.getProviderReference());
    }

    private String handleStripePayment(Payment payment, BigDecimal applicationFeeAmount) {
        try {
            if (payment.getProviderReference() != null && !payment.getProviderReference().trim().isEmpty()) {
                com.stripe.model.PaymentIntent intent =
                        com.stripe.model.PaymentIntent.retrieve(payment.getProviderReference());
                payment.setProviderReference(intent.getId());
                applyStripeIntentStatus(payment, intent.getStatus());
                return intent.getClientSecret();
            }

            String currency = payment.getCurrency() != null ? payment.getCurrency().toLowerCase() : "xaf";
            boolean zeroDecimal = java.util.Set.of(
                    "bif", "clp", "djf", "gnf", "jpy", "kmf", "krw", "mga", "pyg", "rwf",
                    "ugx", "vnd", "vuv", "xaf", "xof", "xpf"
            ).contains(currency);
            long amountInCents = zeroDecimal
                    ? payment.getAmount().longValue()
                    : payment.getAmount().multiply(new BigDecimal(100)).longValue();

            com.stripe.param.PaymentIntentCreateParams.Builder paramsBuilder =
                    com.stripe.param.PaymentIntentCreateParams.builder()
                            .setAmount(amountInCents)
                            .setCurrency(currency)
                            .putMetadata("orderId", payment.getOrderId() != null ? payment.getOrderId().toString() : "")
                            .putMetadata("tenantId", payment.getTenantId() != null ? payment.getTenantId().toString() : "")
                            .setAutomaticPaymentMethods(
                                    com.stripe.param.PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                            .setEnabled(true)
                                            .build());

            String connectedAccountId = getConnectedAccountId(payment.getTenantId());
            if (connectedAccountId != null && applicationFeeAmount != null
                    && applicationFeeAmount.compareTo(BigDecimal.ZERO) > 0) {
                long feeInCents = applicationFeeAmount.multiply(new BigDecimal(100)).longValue();
                paramsBuilder
                        .setApplicationFeeAmount(feeInCents)
                        .setTransferData(
                                com.stripe.param.PaymentIntentCreateParams.TransferData.builder()
                                        .setDestination(connectedAccountId)
                                        .build());
            }

            com.stripe.model.PaymentIntent intent =
                    com.stripe.model.PaymentIntent.create(paramsBuilder.build());
            payment.setProviderReference(intent.getId());
            payment.setStatus("PENDING");
            return intent.getClientSecret();
        } catch (Exception e) {
            log.error("Stripe integration failed during payment creation", e);
            throw new BadRequestException("Stripe error: " + e.getMessage());
        }
    }

    private void handleMobileMoneyPayment(Payment payment, String phoneNumber) {
        try {
            if (phoneNumber == null || phoneNumber.isBlank()) {
                throw new BadRequestException("Phone number is required for mobile money payments");
            }
            String currency = payment.getCurrency() != null ? payment.getCurrency().toUpperCase() : "XAF";
            CampayInitiateResponse campayResponse = campayService.initiatePayment(
                    phoneNumber, payment.getAmount(), currency,
                    payment.getPaymentId() != null ? payment.getPaymentId().toString() : UUID.randomUUID().toString(),
                    "YoEvent ticket purchase");
            payment.setProviderReference(campayResponse.getReference());
            payment.setStatus("PENDING");
        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
            log.error("Campay mobile money initiation failed", e);
            throw new BadRequestException("Mobile money error: " + e.getMessage());
        }
    }

    private void applyStripeIntentStatus(Payment payment, String status) {
        if ("succeeded".equals(status)) {
            payment.setStatus("SUCCESSFUL");
            payment.setPaidAt(LocalDateTime.now());
        } else if ("canceled".equals(status)) {
            payment.setStatus("FAILED");
        } else {
            payment.setStatus("PENDING");
        }
    }

    private String getConnectedAccountId(UUID tenantId) {
        return authServicePort.getTenant(tenantId)
                .filter(t -> t.stripeAccountId() != null && !t.stripeAccountId().isBlank())
                .filter(AuthServicePort.TenantInfo::stripeOnboardingComplete)
                .map(AuthServicePort.TenantInfo::stripeAccountId)
                .orElse(null);
    }
}
