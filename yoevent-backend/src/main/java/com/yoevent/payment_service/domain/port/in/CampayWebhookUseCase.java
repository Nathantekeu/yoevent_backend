package com.yoevent.payment_service.domain.port.in;

public interface CampayWebhookUseCase {

    /**
     * Triggered by a verified Campay webhook callback. Looks up the ticket payment or
     * plan subscription matching the given provider reference and re-checks its status
     * with Campay, applying the same activation logic as manual/polled status checks.
     */
    void handleTransactionUpdate(String reference);
}
