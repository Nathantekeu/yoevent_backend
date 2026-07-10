-- liquibase formatted sql
-- changeset antigravity:15

ALTER TABLE session_speaker ADD COLUMN location_id UUID REFERENCES event_location(location_id) ON DELETE SET NULL;
