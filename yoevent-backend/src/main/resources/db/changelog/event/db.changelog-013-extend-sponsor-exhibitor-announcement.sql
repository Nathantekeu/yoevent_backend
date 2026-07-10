-- liquibase formatted sql
-- changeset antigravity:13

ALTER TABLE sponsor ADD COLUMN website VARCHAR(512);
ALTER TABLE exhibitor ADD COLUMN email VARCHAR(255);
ALTER TABLE announcement ADD COLUMN type VARCHAR(50) DEFAULT 'GENERAL';
