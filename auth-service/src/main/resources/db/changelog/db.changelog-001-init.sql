-- liquibase formatted sql
-- changeset yoevent:1-init-schema
CREATE TABLE platform (
    uuid UUID PRIMARY KEY,
    name VARCHAR(255),
    version VARCHAR(255),
    created_at TIMESTAMP
);

CREATE TABLE subscription_plan (
    plan_id UUID,
    name VARCHAR(255),
    price DECIMAL(19,4),
    billing_cycle VARCHAR(255),
    max_events INTEGER,
    max_users INTEGER,
    max_attendees_per_event INTEGER,
    features_enabled VARCHAR(255),
    created_at TIMESTAMP
);

CREATE TABLE tenant (
    tenant_id UUID,
    platform_id UUID,
    plan_id UUID,
    name VARCHAR(255),
    slug VARCHAR(255),
    logo VARCHAR(255),
    industry_type VARCHAR(255),
    status VARCHAR(255),
    created_at TIMESTAMP
);

CREATE TABLE tenant_settings (
    setting_id UUID,
    tenant_id UUID,
    theme VARCHAR(255),
    timezone VARCHAR(255),
    language VARCHAR(255),
    currency VARCHAR(255),
    custom_domain VARCHAR(255),
    email_sender_name VARCHAR(255),
    notification_prefs VARCHAR(255)
);

CREATE TABLE users (
    user_id UUID,
    tenant_id UUID,
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    email VARCHAR(255),
    phone VARCHAR(255),
    password_hash VARCHAR(255),
    avatar VARCHAR(255),
    status VARCHAR(255),
    email_verified BOOLEAN,
    created_at TIMESTAMP,
    last_login TIMESTAMP
);

CREATE TABLE role (
    role_id UUID,
    tenant_id UUID,
    name VARCHAR(255),
    description VARCHAR(255),
    level VARCHAR(255)
);

CREATE TABLE permission (
    permission_id UUID,
    name VARCHAR(255),
    description VARCHAR(255),
    module VARCHAR(255)
);

CREATE TABLE role_permission (
    id UUID PRIMARY KEY,
    role_id UUID,
    permission_id UUID
);

CREATE TABLE user_role (
    id UUID PRIMARY KEY,
    user_id UUID,
    role_id UUID,
    event_id UUID,
    assigned_at TIMESTAMP,
    assigned_by UUID
);

