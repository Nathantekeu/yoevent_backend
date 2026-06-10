--liquibase formatted sql

--changeset yoevent:004-platform-withdrawal
CREATE TABLE IF NOT EXISTS platform_withdrawal (
    withdrawal_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    amount        NUMERIC(19, 4) NOT NULL,
    note          VARCHAR(500),
    recorded_at   TIMESTAMP
);
