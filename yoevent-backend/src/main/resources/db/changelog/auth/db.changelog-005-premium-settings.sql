-- liquibase formatted sql

-- changeset yoevent:005-premium-settings
ALTER TABLE tenant_settings
    ADD COLUMN IF NOT EXISTS accent_color           VARCHAR(20),
    ADD COLUMN IF NOT EXISTS background_image_url   VARCHAR(500),
    ADD COLUMN IF NOT EXISTS social_links           TEXT,
    ADD COLUMN IF NOT EXISTS custom_css             TEXT;
