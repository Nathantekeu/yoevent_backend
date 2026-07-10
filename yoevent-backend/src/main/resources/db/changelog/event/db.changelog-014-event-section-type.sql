--liquibase formatted sql

--changeset yoevent:014-event-section-type
ALTER TABLE event_section
    ADD COLUMN IF NOT EXISTS section_type VARCHAR(50) NOT NULL DEFAULT 'CUSTOM',
    ADD COLUMN IF NOT EXISTS status        VARCHAR(20) NOT NULL DEFAULT 'ACTIVE';
