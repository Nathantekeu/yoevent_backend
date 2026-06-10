-- liquibase formatted sql
-- changeset yoevent:4-additions

CREATE TABLE event_section (
    section_id UUID PRIMARY KEY,
    tenant_id UUID,
    event_id UUID NOT NULL REFERENCES event(event_id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    image_url VARCHAR(512),
    content TEXT NOT NULL,
    display_order INTEGER DEFAULT 0
);

ALTER TABLE networking ADD COLUMN name VARCHAR(255);
ALTER TABLE networking ADD COLUMN email VARCHAR(255);
ALTER TABLE networking ADD COLUMN phone VARCHAR(50);
ALTER TABLE networking ADD COLUMN role VARCHAR(50);
ALTER TABLE networking ADD COLUMN skills TEXT;
ALTER TABLE networking ADD COLUMN availability VARCHAR(255);
ALTER TABLE networking ADD COLUMN photo_url VARCHAR(512);

ALTER TABLE sponsor ADD COLUMN contact_name VARCHAR(255);
ALTER TABLE sponsor ADD COLUMN email VARCHAR(255);
ALTER TABLE sponsor ADD COLUMN phone VARCHAR(50);
ALTER TABLE sponsor ADD COLUMN message TEXT;
