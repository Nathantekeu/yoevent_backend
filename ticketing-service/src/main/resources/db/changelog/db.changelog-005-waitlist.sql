-- liquibase formatted sql
-- changeset yoevent:5-waitlist

CREATE TABLE IF NOT EXISTS waitlist_entry (
    waitlist_id UUID PRIMARY KEY,
    tenant_id UUID,
    event_id UUID NOT NULL,
    ticket_type_id UUID,
    user_id UUID,
    email VARCHAR(255),
    name VARCHAR(255),
    position INT,
    status VARCHAR(50),
    added_at TIMESTAMP,
    notified_at TIMESTAMP
);
