-- liquibase formatted sql
-- changeset yoevent:7-missing-tables

CREATE TABLE IF NOT EXISTS certificate (
    certificate_id UUID PRIMARY KEY,
    tenant_id UUID,
    event_id UUID REFERENCES event(event_id) ON DELETE CASCADE,
    attendee_id UUID,
    attendee_name VARCHAR(255),
    attendee_email VARCHAR(255),
    issued_at TIMESTAMP,
    certificate_code VARCHAR(255) UNIQUE,
    template_url VARCHAR(512),
    status VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS room (
    room_id UUID PRIMARY KEY,
    tenant_id UUID,
    location_id UUID,
    event_id UUID REFERENCES event(event_id) ON DELETE CASCADE,
    name VARCHAR(255),
    capacity INTEGER,
    description VARCHAR(255),
    floor VARCHAR(255),
    amenities TEXT,
    status VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS staff_member (
    staff_id UUID PRIMARY KEY,
    tenant_id UUID,
    event_id UUID REFERENCES event(event_id) ON DELETE CASCADE,
    user_id UUID,
    name VARCHAR(255),
    email VARCHAR(255),
    role VARCHAR(255),
    shift_start TIMESTAMP,
    shift_end TIMESTAMP,
    check_in_time TIMESTAMP,
    status VARCHAR(50),
    notes TEXT
);

CREATE TABLE IF NOT EXISTS event_resource (
    resource_id UUID PRIMARY KEY,
    tenant_id UUID,
    event_id UUID REFERENCES event(event_id) ON DELETE CASCADE,
    name VARCHAR(255),
    type VARCHAR(255),
    description VARCHAR(255),
    quantity INTEGER,
    location VARCHAR(255),
    status VARCHAR(50)
);
