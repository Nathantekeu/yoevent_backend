package com.yoevent.payment_service.domain.port.out;

import com.yoevent.events.SubscriptionPaymentSuccessfulEvent;

public interface EventPublisherPort {

    void publishSubscriptionPaymentSuccessful(SubscriptionPaymentSuccessfulEvent event);
}
