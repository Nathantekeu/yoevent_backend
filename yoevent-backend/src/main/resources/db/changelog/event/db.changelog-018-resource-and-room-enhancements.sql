-- liquibase formatted sql
-- changeset yoevent:18-resource-and-room-enhancements

-- Add new fields to room table
ALTER TABLE room ADD COLUMN IF NOT EXISTS room_number VARCHAR(50);
ALTER TABLE room ADD COLUMN IF NOT EXISTS room_type VARCHAR(100);
ALTER TABLE room ADD COLUMN IF NOT EXISTS accessibility_features VARCHAR(255);
ALTER TABLE room ADD COLUMN IF NOT EXISTS assigned_session_id UUID REFERENCES session(session_id) ON DELETE SET NULL;
ALTER TABLE room ADD COLUMN IF NOT EXISTS room_manager_id UUID REFERENCES staff_member(staff_id) ON DELETE SET NULL;

-- Add new fields to event_resource table
ALTER TABLE event_resource ADD COLUMN IF NOT EXISTS category VARCHAR(255);
ALTER TABLE event_resource ADD COLUMN IF NOT EXISTS quantity_available INTEGER;
ALTER TABLE event_resource ADD COLUMN IF NOT EXISTS quantity_reserved INTEGER;
ALTER TABLE event_resource ADD COLUMN IF NOT EXISTS quantity_remaining INTEGER;
ALTER TABLE event_resource ADD COLUMN IF NOT EXISTS unit VARCHAR(50);
ALTER TABLE event_resource ADD COLUMN IF NOT EXISTS condition VARCHAR(50);
ALTER TABLE event_resource ADD COLUMN IF NOT EXISTS assigned_room_id UUID REFERENCES room(room_id) ON DELETE SET NULL;
ALTER TABLE event_resource ADD COLUMN IF NOT EXISTS assigned_to UUID REFERENCES staff_member(staff_id) ON DELETE SET NULL;
ALTER TABLE event_resource ADD COLUMN IF NOT EXISTS purchase_date DATE;
ALTER TABLE event_resource ADD COLUMN IF NOT EXISTS purchase_cost DECIMAL(15, 2);
ALTER TABLE event_resource ADD COLUMN IF NOT EXISTS supplier VARCHAR(255);
ALTER TABLE event_resource ADD COLUMN IF NOT EXISTS warranty_expiry DATE;
ALTER TABLE event_resource ADD COLUMN IF NOT EXISTS last_maintenance DATE;
ALTER TABLE event_resource ADD COLUMN IF NOT EXISTS next_maintenance DATE;
ALTER TABLE event_resource ADD COLUMN IF NOT EXISTS barcode VARCHAR(255);
ALTER TABLE event_resource ADD COLUMN IF NOT EXISTS image VARCHAR(255);
ALTER TABLE event_resource ADD COLUMN IF NOT EXISTS notes TEXT;
ALTER TABLE event_resource ADD COLUMN IF NOT EXISTS created_at TIMESTAMP;
ALTER TABLE event_resource ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP;
