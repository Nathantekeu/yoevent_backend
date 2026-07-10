-- liquibase formatted sql
-- changeset yoevent:014-api-keys

CREATE TABLE IF NOT EXISTS tenant_api_key (
    key_id       UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id    UUID         NOT NULL REFERENCES tenant(tenant_id) ON DELETE CASCADE,
    key_hash     VARCHAR(64)  NOT NULL UNIQUE,
    key_prefix   VARCHAR(12)  NOT NULL,
    name         VARCHAR(100) NOT NULL,
    plan_tier    VARCHAR(20)  NOT NULL DEFAULT 'FREE',
    revoked      BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMP    NOT NULL DEFAULT now(),
    last_used_at TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_api_key_tenant   ON tenant_api_key(tenant_id);
CREATE INDEX IF NOT EXISTS idx_api_key_hash     ON tenant_api_key(key_hash);
CREATE INDEX IF NOT EXISTS idx_api_key_revoked  ON tenant_api_key(revoked);
