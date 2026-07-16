-- liquibase formatted sql
-- changeset yoevent:15-subscription-plan-details

ALTER TABLE subscription_plan ADD COLUMN IF NOT EXISTS description VARCHAR(255);
ALTER TABLE subscription_plan ADD COLUMN IF NOT EXISTS currency VARCHAR(10);
ALTER TABLE subscription_plan ADD COLUMN IF NOT EXISTS status VARCHAR(50);
