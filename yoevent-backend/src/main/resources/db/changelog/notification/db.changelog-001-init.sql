-- liquibase formatted sql
-- changeset yoevent:1-init-schema
CREATE TABLE notification (
    notification_id UUID PRIMARY KEY,
    tenant_id UUID, -- Logical link
    user_id UUID, -- Logical link
    type VARCHAR(50) NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE email_campaign (
    campaign_id UUID PRIMARY KEY,
    tenant_id UUID, -- Logical link
    event_id UUID, -- Logical link
    subject VARCHAR(255) NOT NULL,
    body TEXT NOT NULL,
    target_audience VARCHAR(50),
    scheduled_at TIMESTAMP,
    status VARCHAR(20) DEFAULT 'DRAFT'
);

CREATE TABLE invitation (
    invitation_id UUID PRIMARY KEY,
    tenant_id UUID,
    event_id UUID NOT NULL, -- Logical link
    sent_by UUID, -- Logical link
    email VARCHAR(255) NOT NULL,
    status VARCHAR(20) DEFAULT 'SENT',
    token VARCHAR(255) UNIQUE NOT NULL,
    expires_at TIMESTAMP NOT NULL
);

CREATE TABLE audit_log (
    log_id UUID PRIMARY KEY,
    tenant_id UUID, -- Logical link
    user_id UUID, -- Logical link
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50) NOT NULL,
    entity_id UUID,
    metadata JSONB,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

