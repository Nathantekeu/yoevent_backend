-- liquibase formatted sql
-- changeset antigravity:20

ALTER TABLE event ADD COLUMN themes VARCHAR(512);
ALTER TABLE event ADD COLUMN motto VARCHAR(256);
ALTER TABLE event_participants ADD COLUMN availability TEXT;
