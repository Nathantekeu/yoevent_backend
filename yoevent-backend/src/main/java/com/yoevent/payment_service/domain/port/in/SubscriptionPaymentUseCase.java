package com.yoevent.payment_service.domain.port.in;

import com.yoevent.payment_service.domain.model.SubscriptionPayment;

import java.util.List;
import java.util.UUID;

public interface SubscriptionPaymentUseCase {

    List<SubscriptionPayment> findByTenantId(UUID tenantId);

    SubscriptionPayment findById(UUID id);

    SubscriptionResult subscribe(SubscriptionPayment subscriptionPayment, String paymentMethodId, String phoneNumber);

    MobileMoneyStatus checkMobileMoneyStatus(UUID id);

    record SubscriptionResult(SubscriptionPayment subscriptionPayment, String clientSecret) {}

    record MobileMoneyStatus(UUID subscriptionId, String status, String provider, String reference) {}
}
