-- liquibase formatted sql
-- changeset yoevent:003-platform-withdrawal

CREATE TABLE IF NOT EXISTS platform_withdrawal (
    withdrawal_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    amount        DECIMAL(19,4) NOT NULL,
    note          TEXT,
    recorded_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
