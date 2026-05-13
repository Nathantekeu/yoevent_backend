-- liquibase formatted sql
-- changeset yoevent:1-init-schema
CREATE TABLE payment (
    payment_id UUID,
    order_id UUID,
    tenant_id UUID,
    amount DECIMAL(19,4),
    currency VARCHAR(255),
    method VARCHAR(255),
    provider VARCHAR(255),
    provider_reference VARCHAR(255),
    status VARCHAR(255),
    paid_at TIMESTAMP
);

CREATE TABLE refund (
    refund_id UUID,
    payment_id UUID,
    amount DECIMAL(19,4),
    reason VARCHAR(255),
    status VARCHAR(255),
    processed_at TIMESTAMP
);

