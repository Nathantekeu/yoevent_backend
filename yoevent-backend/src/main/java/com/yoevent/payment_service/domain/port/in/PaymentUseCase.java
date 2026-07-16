package com.yoevent.payment_service.domain.port.in;

import com.yoevent.payment_service.domain.model.Payment;

import java.util.List;
import java.util.UUID;

public interface PaymentUseCase {

    List<Payment> findAll();

    List<Payment> findByTenantId(UUID tenantId);

    List<Payment> findByOrderId(UUID orderId);

    List<Payment> findByUserId(UUID userId);

    Payment findById(UUID id);

    PaymentResult save(Payment payment, String phoneNumber, java.math.BigDecimal applicationFeeAmount);

    Payment update(UUID id, Payment payment);

    record PaymentResult(Payment payment, String clientSecret) {}

    void deleteById(UUID id);

    Payment syncStripeStatus(Payment payment);

    MobileMoneyStatus checkMobileMoneyStatus(UUID paymentId);

    record MobileMoneyStatus(UUID paymentId, String status, String provider, String reference) {}
}
