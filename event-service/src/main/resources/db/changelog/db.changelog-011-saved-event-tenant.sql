-- liquibase formatted sql
-- changeset yoevent:11-saved-event-tenant
-- Restore proper tenant_id column on saved_event so the Hibernate @Filter
-- (condition "tenant_id = :tenant_id") actually applies to this table.
-- Migration 005 renamed it to event_tenant_id, breaking multi-tenant isolation.

ALTER TABLE saved_event RENAME COLUMN event_tenant_id TO tenant_id;
CREATE INDEX IF NOT EXISTS idx_saved_event_tenant_id ON saved_event(tenant_id);
