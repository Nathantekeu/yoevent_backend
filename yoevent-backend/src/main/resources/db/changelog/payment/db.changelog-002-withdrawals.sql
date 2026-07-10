-- liquibase formatted sql
-- changeset yoevent:2-withdrawals

CREATE TABLE tenant_withdrawal (
    withdrawal_id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    amount DECIMAL(19,4) NOT NULL,
    currency VARCHAR(10) DEFAULT 'XAF',
    provider VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    provider_reference VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
