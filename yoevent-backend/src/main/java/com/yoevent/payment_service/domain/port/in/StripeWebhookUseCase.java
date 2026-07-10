package com.yoevent.payment_service.domain.port.in;

public interface StripeWebhookUseCase {

    void handlePaymentIntentSucceeded(String providerReference);

    void handlePaymentIntentFailed(String providerReference);

    void handlePaymentIntentCanceled(String providerReference);
}
