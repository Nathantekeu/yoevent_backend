-- liquibase formatted sql
-- changeset yoevent:2-saved-events
CREATE TABLE saved_event (
    id UUID PRIMARY KEY,
    tenant_id UUID,
    user_id UUID NOT NULL,
    event_id UUID NOT NULL REFERENCES event(event_id) ON DELETE CASCADE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, event_id)
);
