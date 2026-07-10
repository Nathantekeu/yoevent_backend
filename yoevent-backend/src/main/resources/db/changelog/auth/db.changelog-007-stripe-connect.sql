-- liquibase formatted sql
-- changeset yoevent:007-stripe-connect

ALTER TABLE tenant
    ADD COLUMN IF NOT EXISTS stripe_account_id         VARCHAR(255),
    ADD COLUMN IF NOT EXISTS stripe_onboarding_complete BOOLEAN DEFAULT FALSE;
