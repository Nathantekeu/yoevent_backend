-- liquibase formatted sql
-- changeset yoevent:6-location-fields

ALTER TABLE coupon ADD COLUMN IF NOT EXISTS location_id UUID;
ALTER TABLE ticket_type ADD COLUMN IF NOT EXISTS location_id UUID;
ALTER TABLE registration ADD COLUMN IF NOT EXISTS location_id UUID;
ALTER TABLE waitlist_entry ADD COLUMN IF NOT EXISTS location_id UUID;
