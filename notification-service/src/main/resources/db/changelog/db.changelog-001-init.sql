-- liquibase formatted sql
-- changeset yoevent:1-init-schema
CREATE TABLE notification (
    notification_id UUID,
    tenant_id UUID,
    user_id UUID,
    type VARCHAR(255),
    title VARCHAR(255),
    message VARCHAR(255),
    is_read BOOLEAN,
    sent_at TIMESTAMP
);

CREATE TABLE email_campaign (
    campaign_id UUID,
    tenant_id UUID,
    event_id UUID,
    subject VARCHAR(255),
    body VARCHAR(255),
    target_audience VARCHAR(255),
    scheduled_at TIMESTAMP,
    status VARCHAR(255)
);

CREATE TABLE invitation (
    invitation_id UUID,
    event_id UUID,
    sent_by UUID,
    email VARCHAR(255),
    status VARCHAR(255),
    token VARCHAR(255),
    expires_at TIMESTAMP
);

CREATE TABLE audit_log (
    log_id UUID,
    tenant_id UUID,
    user_id UUID,
    action VARCHAR(255),
    entity_type VARCHAR(255),
    entity_id UUID,
    metadata VARCHAR(255),
    timestamp TIMESTAMP
);

