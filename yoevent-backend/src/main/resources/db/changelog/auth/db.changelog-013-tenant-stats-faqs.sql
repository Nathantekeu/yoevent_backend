-- liquibase formatted sql
-- changeset yoevent:13-tenant-stats-faqs
ALTER TABLE tenant ADD COLUMN IF NOT EXISTS attendee_count_stat INT DEFAULT 0;
ALTER TABLE tenant ADD COLUMN IF NOT EXISTS event_count_stat INT DEFAULT 0;
ALTER TABLE tenant ADD COLUMN IF NOT EXISTS partner_count_stat INT DEFAULT 0;
ALTER TABLE tenant ADD COLUMN IF NOT EXISTS faqs_json VARCHAR(4096) DEFAULT '[]';
