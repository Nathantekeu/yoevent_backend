package com.yoevent.events;

public final class KafkaTopics {

    public static final String EVENT_LIFECYCLE = "event-lifecycle";
    public static final String EVENT_CANCELLED = "event-cancelled";
    public static final String TICKET_PURCHASED = "ticket-purchased";
    public static final String REGISTRATION_CONFIRMED = "registration-confirmed";
    public static final String SUBSCRIPTION_PAYMENT_SUCCESSFUL = "subscription-payment-successful";
    public static final String VOLUNTEER_ACCEPTED = "volunteer-accepted";
    public static final String SPONSOR_ACCEPTED = "sponsor-accepted";
    public static final String ATTENDEE_NOTIFICATION = "attendee-notification";
    public static final String TENANT_PLAN_CHANGED = "tenant.plan.changed";
    public static final String TENANT_DELETED = "tenant-deleted";

    private KafkaTopics() {
    }
}
