-- liquibase formatted sql
-- changeset yoevent:9-remediation

ALTER TABLE tenant RENAME COLUMN logo TO logo_url;
ALTER TABLE tenant ALTER COLUMN logo_url TYPE VARCHAR(512);
ALTER TABLE tenant ADD COLUMN IF NOT EXISTS logo_public_id VARCHAR(255);
ALTER TABLE tenant ADD COLUMN IF NOT EXISTS banner_public_id VARCHAR(255);
ALTER TABLE tenant ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE tenant ADD COLUMN IF NOT EXISTS owner_user_id UUID REFERENCES users(user_id);
ALTER TABLE tenant ADD COLUMN IF NOT EXISTS contact_email VARCHAR(255);

ALTER TABLE tenant_settings ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE tenant_settings ADD COLUMN IF NOT EXISTS stripe_payout_enabled BOOLEAN DEFAULT FALSE;
ALTER TABLE tenant_settings DROP COLUMN IF EXISTS payout_card_number;
ALTER TABLE tenant_settings DROP COLUMN IF EXISTS payout_card_expiry;

CREATE UNIQUE INDEX IF NOT EXISTS uq_tenant_settings_tenant ON tenant_settings(tenant_id);

CREATE TABLE IF NOT EXISTS media_asset (
    asset_id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenant(tenant_id) ON DELETE CASCADE,
    owner_type VARCHAR(50) NOT NULL,
    owner_id UUID NOT NULL,
    asset_type VARCHAR(50) NOT NULL,
    url VARCHAR(512) NOT NULL,
    public_id VARCHAR(255),
    mime_type VARCHAR(100),
    file_size_bytes BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE users ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE users ADD COLUMN IF NOT EXISTS avatar_public_id VARCHAR(255);

ALTER TABLE subscription_plan ADD COLUMN IF NOT EXISTS stripe_price_id VARCHAR(255);
ALTER TABLE subscription_plan ADD COLUMN IF NOT EXISTS is_active BOOLEAN DEFAULT TRUE;
ALTER TABLE subscription_plan ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

CREATE UNIQUE INDEX IF NOT EXISTS uq_role_tenant_name ON role(tenant_id, name) WHERE tenant_id IS NOT NULL;
