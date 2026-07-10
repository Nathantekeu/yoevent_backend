--liquibase formatted sql

--changeset yoevent:006-subscription-momo
ALTER TABLE subscription_payment ADD COLUMN IF NOT EXISTS provider_reference VARCHAR(255);
