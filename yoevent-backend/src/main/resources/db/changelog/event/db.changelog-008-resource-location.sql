-- liquibase formatted sql
-- changeset yoevent:8-location-fields

ALTER TABLE event_resource ADD COLUMN IF NOT EXISTS location_id UUID;
ALTER TABLE track ADD COLUMN IF NOT EXISTS location_id UUID;
ALTER TABLE session ADD COLUMN IF NOT EXISTS location_id UUID;
ALTER TABLE exhibitor ADD COLUMN IF NOT EXISTS location_id UUID;
ALTER TABLE event_schedule ADD COLUMN IF NOT EXISTS location_id UUID;
ALTER TABLE staff_member ADD COLUMN IF NOT EXISTS location_id UUID;
