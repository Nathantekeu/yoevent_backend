-- liquibase formatted sql

-- changeset yoevent:004-branding-fields
ALTER TABLE tenant_settings
    ADD COLUMN IF NOT EXISTS primary_color   VARCHAR(20),
    ADD COLUMN IF NOT EXISTS secondary_color VARCHAR(20),
    ADD COLUMN IF NOT EXISTS font_family     VARCHAR(100),
    ADD COLUMN IF NOT EXISTS favicon_url     VARCHAR(500);
