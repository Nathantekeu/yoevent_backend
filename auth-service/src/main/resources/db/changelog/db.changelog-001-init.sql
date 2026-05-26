-- liquibase formatted sql
-- changeset yoevent:1-init-schema
CREATE TABLE platform (
    uuid UUID PRIMARY KEY,
    tenant_id UUID,
    name VARCHAR(255) NOT NULL,
    version VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE subscription_plan (
    plan_id UUID PRIMARY KEY,
    tenant_id UUID,
    name VARCHAR(255) NOT NULL,
    price DECIMAL(19,4) NOT NULL,
    billing_cycle VARCHAR(255),
    max_events INTEGER,
    max_users INTEGER,
    max_attendees_per_event INTEGER,
    features_enabled VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE tenant (
    tenant_id UUID PRIMARY KEY,
    platform_id UUID REFERENCES platform(uuid),
    plan_id UUID REFERENCES subscription_plan(plan_id),
    name VARCHAR(255) NOT NULL,
    slug VARCHAR(255) UNIQUE NOT NULL,
    logo VARCHAR(255),
    industry_type VARCHAR(255),
    status VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE tenant_settings (
    setting_id UUID PRIMARY KEY,
    tenant_id UUID REFERENCES tenant(tenant_id) ON DELETE CASCADE,
    theme VARCHAR(255),
    timezone VARCHAR(255),
    language VARCHAR(255),
    currency VARCHAR(255),
    custom_domain VARCHAR(255),
    email_sender_name VARCHAR(255),
    notification_prefs VARCHAR(255)
);

CREATE TABLE users (
    user_id UUID PRIMARY KEY,
    tenant_id UUID REFERENCES tenant(tenant_id),
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(255),
    password_hash VARCHAR(255) NOT NULL,
    avatar VARCHAR(255),
    status VARCHAR(255),
    email_verified BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP
);

CREATE TABLE role (
    role_id UUID PRIMARY KEY,
    tenant_id UUID REFERENCES tenant(tenant_id),
    name VARCHAR(255) NOT NULL,
    description VARCHAR(255),
    level VARCHAR(255)
);

CREATE TABLE permission (
    permission_id UUID PRIMARY KEY,
    tenant_id UUID,
    name VARCHAR(255) UNIQUE NOT NULL,
    description VARCHAR(255),
    module VARCHAR(255)
);

CREATE TABLE role_permission (
    id UUID PRIMARY KEY,
    tenant_id UUID,
    role_id UUID REFERENCES role(role_id) ON DELETE CASCADE,
    permission_id UUID REFERENCES permission(permission_id) ON DELETE CASCADE
);

CREATE TABLE user_role (
    id UUID PRIMARY KEY,
    tenant_id UUID,
    user_id UUID REFERENCES users(user_id) ON DELETE CASCADE,
    role_id UUID REFERENCES role(role_id) ON DELETE CASCADE,
    event_id UUID, -- Logical link to event-service
    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    assigned_by UUID
);

