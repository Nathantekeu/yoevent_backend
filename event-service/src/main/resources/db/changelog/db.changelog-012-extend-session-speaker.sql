-- liquibase formatted sql
-- changeset antigravity:12

ALTER TABLE session_speaker ADD COLUMN event_id UUID REFERENCES event(event_id) ON DELETE CASCADE;
ALTER TABLE session_speaker ADD COLUMN name VARCHAR(255);
ALTER TABLE session_speaker ADD COLUMN bio TEXT;
ALTER TABLE session_speaker ADD COLUMN company VARCHAR(255);
ALTER TABLE session_speaker ADD COLUMN title VARCHAR(255);
ALTER TABLE session_speaker ADD COLUMN photo_url VARCHAR(255);
