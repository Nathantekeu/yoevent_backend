-- liquibase formatted sql
-- changeset antigravity:21

ALTER TABLE announcement ADD COLUMN session_id UUID REFERENCES session(session_id) ON DELETE CASCADE;
