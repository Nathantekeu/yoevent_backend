-- liquibase formatted sql
-- changeset yoevent:006-commission-settings

CREATE TABLE IF NOT EXISTS platform_commission_settings (
    id                        UUID PRIMARY KEY,
    base_commission_rate      DECIMAL(5,2)  NOT NULL DEFAULT 10.00,
    premium_commission_flat_fee DECIMAL(19,4) NOT NULL DEFAULT 2.0000,
    updated_at                TIMESTAMP
);

-- Seed the singleton row with safe defaults so GET /commission always returns data
INSERT INTO platform_commission_settings (id, base_commission_rate, premium_commission_flat_fee, updated_at)
VALUES ('00000000-0000-0000-0000-000000000001', 10.00, 2.0000, NOW())
ON CONFLICT (id) DO NOTHING;
