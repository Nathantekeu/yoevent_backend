-- liquibase formatted sql
-- changeset yoevent:6-outbox

CREATE TABLE IF NOT EXISTS outbox_event (
    id UUID PRIMARY KEY,
    topic VARCHAR(255) NOT NULL,
    message_key VARCHAR(255),
    payload TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    processed_at TIMESTAMP,
    status VARCHAR(50) DEFAULT 'PENDING'
);

CREATE INDEX IF NOT EXISTS idx_outbox_pending ON outbox_event(status, created_at) WHERE status = 'PENDING';
