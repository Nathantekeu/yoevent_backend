-- liquibase formatted sql
-- changeset yoevent:1-init-schema
CREATE TABLE payment (
    payment_id UUID PRIMARY KEY,
    order_id UUID NOT NULL, -- Logical link
    tenant_id UUID NOT NULL, -- Logical link
    amount DECIMAL(19,4) NOT NULL,
    currency VARCHAR(10) DEFAULT 'USD',
    method VARCHAR(50),
    provider VARCHAR(50),
    provider_reference VARCHAR(255),
    status VARCHAR(20) DEFAULT 'PENDING',
    paid_at TIMESTAMP
);

CREATE TABLE refund (
    refund_id UUID PRIMARY KEY,
    payment_id UUID REFERENCES payment(payment_id) ON DELETE CASCADE,
    amount DECIMAL(19,4) NOT NULL,
    reason TEXT,
    status VARCHAR(20) DEFAULT 'PENDING',
    processed_at TIMESTAMP
);

