-- liquibase formatted sql
-- changeset yoevent:8-payouts

ALTER TABLE tenant_settings ADD COLUMN payout_momo_number VARCHAR(50);
ALTER TABLE tenant_settings ADD COLUMN payout_momo_provider VARCHAR(50);
ALTER TABLE tenant_settings ADD COLUMN payout_card_number VARCHAR(50);
ALTER TABLE tenant_settings ADD COLUMN payout_card_expiry VARCHAR(10);
