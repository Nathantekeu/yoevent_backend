-- liquibase formatted sql
-- changeset yoevent:2-fix-audit-log-metadata-type
ALTER TABLE audit_log ALTER COLUMN metadata TYPE TEXT;
