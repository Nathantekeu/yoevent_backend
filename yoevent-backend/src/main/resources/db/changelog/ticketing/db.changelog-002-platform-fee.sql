-- liquibase formatted sql
-- changeset yoevent:002-platform-fee

ALTER TABLE orders
    ADD COLUMN IF NOT EXISTS platform_fee DECIMAL(19,4) DEFAULT 0;
