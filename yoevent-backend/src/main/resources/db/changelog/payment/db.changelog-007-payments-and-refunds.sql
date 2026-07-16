-- liquibase formatted sql
-- changeset yoevent:7-payments-and-refunds

ALTER TABLE platform_withdrawal ADD COLUMN IF NOT EXISTS tenant_id UUID REFERENCES tenant(tenant_id);
ALTER TABLE refund ADD COLUMN IF NOT EXISTS user_id UUID;
