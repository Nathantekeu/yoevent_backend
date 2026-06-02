-- liquibase formatted sql
-- changeset yoevent:3-tenant-scoped-email
-- Drop the global unique constraint on email so different tenants can share an email address
ALTER TABLE users DROP CONSTRAINT IF EXISTS users_email_key;

-- Add a partial unique index: email is globally unique when tenant_id is NULL (super-admin / attendees),
-- and unique per tenant when tenant_id is set.
CREATE UNIQUE INDEX IF NOT EXISTS idx_users_email_global
    ON users (email)
    WHERE tenant_id IS NULL;

CREATE UNIQUE INDEX IF NOT EXISTS idx_users_email_per_tenant
    ON users (tenant_id, email)
    WHERE tenant_id IS NOT NULL;
