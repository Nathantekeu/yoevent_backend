-- liquibase formatted sql
-- changeset yoevent:2-tenant-type-and-banner

ALTER TABLE tenant ADD COLUMN IF NOT EXISTS type VARCHAR(50) DEFAULT 'INDIVIDUAL';
ALTER TABLE tenant ADD COLUMN IF NOT EXISTS banner_url VARCHAR(500);
