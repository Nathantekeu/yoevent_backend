-- liquibase formatted sql
-- changeset yoevent:9-volunteer-opening-and-sponsor-dates

ALTER TABLE sponsorship_package ADD COLUMN IF NOT EXISTS application_start TIMESTAMP;
ALTER TABLE sponsorship_package ADD COLUMN IF NOT EXISTS application_end TIMESTAMP;

CREATE TABLE IF NOT EXISTS volunteer_opening (
    opening_id UUID PRIMARY KEY,
    tenant_id UUID,
    event_id UUID REFERENCES event(event_id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    requirements TEXT,
    application_start TIMESTAMP,
    application_end TIMESTAMP,
    max_volunteers INTEGER,
    status VARCHAR(50) DEFAULT 'ACTIVE'
);
